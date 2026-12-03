import { createContext, useContext, useEffect, useState } from "react";

const AuthContext = createContext(null);

const STORAGE_KEY = "bharat_poll_session";

/**
 * Holds { accessToken, refreshToken, voterId }. Persisted to localStorage so
 * a page refresh doesn't force re-verification — acceptable for an MVP demo.
 * In production, keep the access token in memory only and put the refresh
 * token in an httpOnly, Secure, SameSite=Strict cookie so it's never
 * reachable from JavaScript (XSS protection).
 */
export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  });

  useEffect(() => {
    if (session) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    } else {
      localStorage.removeItem(STORAGE_KEY);
    }
  }, [session]);

  function login(newSession) {
    setSession(newSession);
  }

  function logout() {
    setSession(null);
  }

  return (
    <AuthContext.Provider value={{ session, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside AuthProvider");
  return ctx;
}
