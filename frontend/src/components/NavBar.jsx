import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function NavBar() {
  const { session, logout } = useAuth();

  return (
    <nav className="navbar">
      <Link to="/" className="navbar__brand">Bharat Poll</Link>
      <div className="navbar__links">
        <Link to="/vote">Vote</Link>
        <Link to="/admin/new-poll">Admin: new poll</Link>
        {session ? (
          <button className="navbar__logout" onClick={logout}>Sign out</button>
        ) : (
          <Link to="/register">Verify &amp; vote</Link>
        )}
      </div>
    </nav>
  );
}
