const AUTH_BASE = import.meta.env.VITE_AUTH_API_URL || "http://localhost:8081/api/auth";
const VOTE_BASE = import.meta.env.VITE_VOTE_API_URL || "http://localhost:8082/api";

async function handle(response) {
  if (response.status === 204) return true;
  const body = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(body.error || "Request failed");
  }
  return body;
}

function authHeader(token) {
  return { Authorization: `Bearer ${token}` };
}

// ---- auth-service ----

export async function registerVoter({ documentType, documentNumber, isNri, countryOfResidence }) {
  const response = await fetch(`${AUTH_BASE}/register`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ documentType, documentNumber, isNri, countryOfResidence }),
  });
  return handle(response);
}

export async function refreshAccessToken(refreshToken) {
  const response = await fetch(`${AUTH_BASE}/refresh`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ refreshToken }),
  });
  return handle(response);
}

export async function getProfile(accessToken) {
  const response = await fetch(`${AUTH_BASE}/me`, {
    headers: authHeader(accessToken),
  });
  return handle(response);
}

// ---- vote-service ----

export async function listPolls() {
  const response = await fetch(`${VOTE_BASE}/polls`);
  return handle(response);
}

export async function getPoll(pollId) {
  const response = await fetch(`${VOTE_BASE}/polls/${pollId}`);
  return handle(response);
}

export async function createPoll(poll, adminKey) {
  const response = await fetch(`${VOTE_BASE}/polls`, {
    method: "POST",
    headers: { "Content-Type": "application/json", "X-Admin-Key": adminKey },
    body: JSON.stringify(poll),
  });
  return handle(response);
}

export async function castVote(pollId, choice, accessToken) {
  const response = await fetch(`${VOTE_BASE}/votes/${pollId}`, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeader(accessToken) },
    body: JSON.stringify({ choice }),
  });
  return handle(response);
}

export async function getVoteStatus(pollId, accessToken) {
  const response = await fetch(`${VOTE_BASE}/votes/${pollId}/status`, {
    headers: authHeader(accessToken),
  });
  return handle(response);
}

export async function getResults(pollId, adminKey) {
  const response = await fetch(`${VOTE_BASE}/polls/${pollId}/results`, {
    headers: { "X-Admin-Key": adminKey },
  });
  return handle(response);
}
