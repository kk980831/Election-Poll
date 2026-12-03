import { useState } from "react";
import { registerVoter } from "../services/api";

const DOCUMENT_LABELS = {
  VOTER_ID: "Voter ID (EPIC number)",
  AADHAAR: "Aadhaar",
  PAN: "PAN",
  PASSPORT: "Indian Passport",
};

export default function VoterRegistration({ onVerified }) {
  const [isNri, setIsNri] = useState(false);
  const [documentType, setDocumentType] = useState("VOTER_ID");
  const [documentNumber, setDocumentNumber] = useState("");
  const [countryOfResidence, setCountryOfResidence] = useState("");
  const [status, setStatus] = useState("idle"); // idle | verifying | error
  const [error, setError] = useState("");

  const availableDocTypes = isNri ? ["PASSPORT"] : ["VOTER_ID", "AADHAAR", "PAN", "PASSPORT"];

  async function handleSubmit(e) {
    e.preventDefault();
    setStatus("verifying");
    setError("");
    try {
      const result = await registerVoter({
        documentType: isNri ? "PASSPORT" : documentType,
        documentNumber,
        isNri,
        countryOfResidence: isNri ? countryOfResidence : undefined,
      });
      onVerified(result);
    } catch (err) {
      setStatus("error");
      setError(err.message);
    }
  }

  return (
    <form className="verify-form" onSubmit={handleSubmit}>
      <h2>Verify your identity to vote</h2>
      <p className="verify-form__subtitle">
        Accepted for Indian residents: Voter ID, Aadhaar, or PAN. NRIs verify with an Indian passport.
      </p>

      <label className="verify-form__toggle">
        <input
          type="checkbox"
          checked={isNri}
          onChange={(e) => {
            setIsNri(e.target.checked);
            setDocumentType("PASSPORT");
          }}
        />
        I am a Non-Resident Indian (NRI)
      </label>

      {!isNri && (
        <label>
          Document type
          <select value={documentType} onChange={(e) => setDocumentType(e.target.value)}>
            {availableDocTypes.map((type) => (
              <option key={type} value={type}>{DOCUMENT_LABELS[type]}</option>
            ))}
          </select>
        </label>
      )}

      <label>
        {isNri ? DOCUMENT_LABELS.PASSPORT + " number" : DOCUMENT_LABELS[documentType] + " number"}
        <input
          type="text"
          value={documentNumber}
          onChange={(e) => setDocumentNumber(e.target.value)}
          placeholder={isNri ? "N1234567" : "Enter number"}
          required
          autoComplete="off"
        />
      </label>

      {isNri && (
        <label>
          Country of residence
          <input
            type="text"
            value={countryOfResidence}
            onChange={(e) => setCountryOfResidence(e.target.value)}
            placeholder="e.g. United Arab Emirates"
            required
          />
        </label>
      )}

      {error && <p className="verify-form__error">{error}</p>}

      <button type="submit" disabled={status === "verifying"}>
        {status === "verifying" ? "Verifying..." : "Verify & continue"}
      </button>

      <p className="verify-form__footnote">
        Your document number is used once to verify eligibility and is never stored — only a
        one-way cryptographic hash is kept, so it can't be recovered even from our own database.
      </p>
    </form>
  );
}
