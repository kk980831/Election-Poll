import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { createPoll } from "../services/api";

export default function AdminCreatePollPage() {
  const navigate = useNavigate();
  const [adminKey, setAdminKey] = useState("");
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [optionsText, setOptionsText] = useState("");
  const [opensAt, setOpensAt] = useState("");
  const [closesAt, setClosesAt] = useState("");
  const [nriEligible, setNriEligible] = useState(true);
  const [error, setError] = useState("");

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    try {
      const poll = await createPoll(
        {
          title,
          description,
          candidateOptions: optionsText.split(",").map((o) => o.trim()).filter(Boolean),
          opensAt: new Date(opensAt).toISOString(),
          closesAt: new Date(closesAt).toISOString(),
          nriEligible,
        },
        adminKey
      );
      navigate(`/results/${poll.id}`);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <form className="verify-form" onSubmit={handleSubmit}>
      <h2>Create a poll</h2>
      <p className="verify-form__subtitle">
        Admin only — requires the platform's admin key (set via ADMIN_KEY on vote-service).
      </p>

      <label>
        Admin key
        <input type="password" value={adminKey} onChange={(e) => setAdminKey(e.target.value)} required />
      </label>
      <label>
        Title
        <input type="text" value={title} onChange={(e) => setTitle(e.target.value)} required />
      </label>
      <label>
        Description
        <input type="text" value={description} onChange={(e) => setDescription(e.target.value)} />
      </label>
      <label>
        Options (comma-separated)
        <input
          type="text"
          value={optionsText}
          onChange={(e) => setOptionsText(e.target.value)}
          placeholder="Candidate A, Candidate B, Candidate C"
          required
        />
      </label>
      <label>
        Opens at
        <input type="datetime-local" value={opensAt} onChange={(e) => setOpensAt(e.target.value)} required />
      </label>
      <label>
        Closes at
        <input type="datetime-local" value={closesAt} onChange={(e) => setClosesAt(e.target.value)} required />
      </label>
      <label className="verify-form__toggle">
        <input type="checkbox" checked={nriEligible} onChange={(e) => setNriEligible(e.target.checked)} />
        NRIs (passport-verified) may vote in this poll
      </label>

      {error && <p className="verify-form__error">{error}</p>}

      <button type="submit">Create poll</button>
    </form>
  );
}
