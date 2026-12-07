package skolereise.domain

import jakarta.persistence.CollectionTable
import jakarta.persistence.ElementCollection
import jakarta.persistence.Embeddable
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import java.time.Instant
import java.time.LocalDateTime

// ---------------------------------------------------------------------------
// Enums
// ---------------------------------------------------------------------------

/** Elevgrupper en sjåfør kan krysse av for at hen tar. Et valg sjåføren gjør. */
enum class Elevgruppe { SAERSKILTE_BEHOV }

/** Fysiske egenskaper ved kjøretøyet. Har ingenting med sjåførens vilje å gjøre. */
enum class Kjoretoykrav { RULLESTOLPLASS }

/** Faste valg for stikkord. Brukes i både «Tåler ikke» og «Hjelper». */
enum class StikkordValg {
    // Typisk «Tåler ikke»
    MUSIKK,
    TELEFONSAMTALER,
    STERK_LUKT,
    HOYE_LYDER,

    // Typisk «Hjelper»
    ROLIG_STEMME,
    SI_HVA_SOM_SKJER,
    FAST_SETE,
}

enum class Retning { TIL_SKOLE, FRA_SKOLE }

enum class TurStatus { PLANLAGT, TILDELT, INGEN_PASSENDE_SJAFOR, FULLFORT }

// ---------------------------------------------------------------------------
// Stikkord
// ---------------------------------------------------------------------------

/**
 * Et stikkord er enten et fast valg ELLER egen tekst, aldri begge og aldri ingen.
 *
 * Konstruktøren har bevisst ingen standardverdier: da lager ikke Kotlin en egen
 * tom konstruktør som kjører init-blokken. Hibernate bruker i stedet den tomme
 * konstruktøren som kotlin-jpa-pluginen lager, og den hopper over valideringen.
 */
@Embeddable
class Stikkord(
    @Enumerated(EnumType.STRING)
    var fastValg: StikkordValg?,
    var egenTekst: String?,
) {
    init {
        require((fastValg == null) != egenTekst.isNullOrBlank()) {
            "Et stikkord må ha enten et fast valg eller egen tekst, ikke begge eller ingen."
        }
    }

    companion object {
        fun valg(valg: StikkordValg) = Stikkord(fastValg = valg, egenTekst = null)
        fun tekst(tekst: String) = Stikkord(fastValg = null, egenTekst = tekst)
    }
}

// ---------------------------------------------------------------------------
// Entiteter
// ---------------------------------------------------------------------------

@Entity
class Sjafor(
    var navn: String,
    var telefon: String,
    var skiltnummer: String,

    /** Demoknappen «Fast sjåfør er syk i dag» setter denne til false. */
    var tilgjengelig: Boolean = true,

    /** Avkrysningen: hvilke elevgrupper sjåføren tar. */
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    var tarGrupper: MutableSet<Elevgruppe> = mutableSetOf(),

    /** Hva bilen har. */
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    var kjoretoy: MutableSet<Kjoretoykrav> = mutableSetOf(),

    @Id @GeneratedValue
    var id: Long? = null,
)

/**
 * Bare fornavn, adresse og skole lagres om eleven (dataminimering).
 * Stikkordene er sensitive og skal bare vises til sjåføren som er tildelt turen.
 */
@Entity
class Elev(
    var fornavn: String,
    var adresse: String,
    var skole: String,

    @ManyToOne(fetch = FetchType.LAZY)
    var fastSjafor: Sjafor? = null,

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    var grupper: MutableSet<Elevgruppe> = mutableSetOf(),

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    var kjoretoykrav: MutableSet<Kjoretoykrav> = mutableSetOf(),

    // Listene er LAZY med vilje: Hibernate tillater ikke flere EAGER-lister
    // på samme entitet (MultipleBagFetchException).
    @ElementCollection
    @CollectionTable(name = "elev_taaler_ikke")
    var taalerIkke: MutableList<Stikkord> = mutableListOf(),

    @ElementCollection
    @CollectionTable(name = "elev_hjelper")
    var hjelper: MutableList<Stikkord> = mutableListOf(),

    @Id @GeneratedValue
    var id: Long? = null,
)

/** Adressene hentes fra eleven ut fra retningen, så de lagres ikke på nytt her. */
@Entity
class Tur(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    var elev: Elev,

    var tidspunkt: LocalDateTime,

    @Enumerated(EnumType.STRING)
    var retning: Retning,

    @ManyToOne(fetch = FetchType.LAZY)
    var tildelt: Sjafor? = null,

    @Enumerated(EnumType.STRING)
    var status: TurStatus = TurStatus.PLANLAGT,

    @Id @GeneratedValue
    var id: Long? = null,
)

/**
 * En hendelse når sjåføren på en tur endres. Gir foresatte historikk
 * (hva, når, hvorfor) og er grunnlaget for forvarselet til foresatte og elev.
 */
@Entity
class Endring(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    var tur: Tur,

    var tidspunkt: Instant,

    @ManyToOne(fetch = FetchType.LAZY)
    var fraSjafor: Sjafor?,

    @ManyToOne(fetch = FetchType.LAZY)
    var tilSjafor: Sjafor?,

    /** F.eks. «Fast sjåfør er ikke tilgjengelig». */
    var aarsak: String,

    @Id @GeneratedValue
    var id: Long? = null,
)
