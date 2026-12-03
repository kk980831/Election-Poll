import { useState } from "react";
import { useParams } from "react-router-dom";
import { getResults } from "../services/api";

export default function ResultsPage() {
  const { pollId } = useParams();
  const [adminKey, setAdminKey] = useState("");
  const [results, setResults] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleFetch(e) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const data = await getResults(pollId, adminKey);
      setResults(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="voting-booth">
      <h2>Poll results</h2>
      <form onSubmit={handleFetch} className="verify-form">
        <label>
          Admin key
          <input type="password" value={adminKey} onChange={(e) => setAdminKey(e.target.value)} required />
        </label>
        {error && <p className="verify-form__error">{error}</p>}
        <button type="submit" disabled={loading}>{loading ? "Tallying..." : "Decrypt & tally"}</button>
      </form>

      {results && (
        <div className="voting-booth__poll">
          <h3>{results.pollTitle}</h3>
          <p>{results.totalVotes} total votes</p>
          <ul>
            {Object.entries(results.tally).map(([option, count]) => (
              <li key={option}>{option}: {count}</li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
