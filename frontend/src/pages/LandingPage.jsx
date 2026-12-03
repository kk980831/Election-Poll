import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function LandingPage() {
  const { session } = useAuth();

  return (
    <section className="landing">
      <h1>Secure voting for Indian citizens and NRIs</h1>
      <p>
        Verify once with your Voter ID, Aadhaar, PAN, or Indian passport, then
        vote in any open poll. Every ballot is encrypted end-to-end and never
        linked back to your identity.
      </p>
      <Link className="landing__cta" to={session ? "/vote" : "/register"}>
        {session ? "Go to voting booth" : "Verify your identity"}
      </Link>
    </section>
  );
}
