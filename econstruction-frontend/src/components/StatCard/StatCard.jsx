import './StatCard.css'

function StatCard({ label, value, hint }) {
  return (
    <article className="statCard">
      <span>{label}</span>
      <strong>{value}</strong>
      <p>{hint}</p>
    </article>
  )
}

export default StatCard
