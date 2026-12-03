import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { listPolls, castVote, getVoteStatus } from "../services/api";

export default function VotingBooth({ accessToken }) {
  const [polls, setPolls] = useState([]);
  const [selections, setSelections] = useState({});
  const [confirmed, setConfirmed] = useState({});
  const [error, setError] = useState("");

  useEffect(() => {
    listPolls().then(async (fetchedPolls) => {
      setPolls(fetchedPolls);
      const statuses = await Promise.all(
        fetchedPolls.map((poll) =>
          getVoteStatus(poll.id, accessToken).catch(() => ({ hasVoted: false }))
        )
      );
      const confirmedMap = {};
      fetchedPolls.forEach((poll, i) => {
        if (statuses[i].hasVoted) confirmedMap[poll.id] = true;
      });
      setConfirmed(confirmedMap);
    }).catch((err) => setError(err.message));
  }, [accessToken]);

  async function handleVote(pollId) {
    setError("");
    const choice = selections[pollId];
    if (!choice) return;
    try {
      await castVote(pollId, choice, accessToken);
      setConfirmed((prev) => ({ ...prev, [pollId]: true }));
    } catch (err) {
      setError(err.message);
    }
  }

  if (polls.length === 0) {
    return <p className="voting-booth__empty">No polls are open right now.</p>;
  }

  return (
    <div className="voting-booth">
      <h2>Cast your vote</h2>
      {error && <p className="voting-booth__error">{error}</p>}

      {polls.map((poll) => (
        <div key={poll.id} className="voting-booth__poll">
          <h3>{poll.title}</h3>
          <p>{poll.description}</p>

          {confirmed[poll.id] ? (
            <p className="voting-booth__confirmed">
              ✓ Your vote has been recorded and encrypted.{" "}
              <Link to={`/results/${poll.id}`}>View results</Link> once the poll closes.
            </p>
          ) : (
            <>
              <div className="voting-booth__options">
                {poll.candidateOptions.map((option) => (
                  <label key={option} className="voting-booth__option">
                    <input
                      type="radio"
                      name={`poll-${poll.id}`}
                      value={option}
                      checked={selections[poll.id] === option}
                      onChange={() => setSelections((prev) => ({ ...prev, [poll.id]: option }))}
                    />
                    {option}
                  </label>
                ))}
              </div>
              <button onClick={() => handleVote(poll.id)} disabled={!selections[poll.id]}>
                Submit vote
              </button>
            </>
          )}
        </div>
      ))}
    </div>
  );
}
