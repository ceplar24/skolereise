const roller = ['Planlegger', 'Foresatt', 'Sjåfør', 'Elev']

function App() {
  return (
    <main className="side">
      <h1>Skolereise</h1>
      <p>Ett barns behov, fra plan til bil.</p>
      <div className="roller">
        {roller.map((rolle) => (
          <section key={rolle} className="rolle" aria-labelledby={`rolle-${rolle}`}>
            <h2 id={`rolle-${rolle}`}>{rolle}</h2>
            <p>Kommer snart.</p>
          </section>
        ))}
      </div>
    </main>
  )
}

export default App
