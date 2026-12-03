import { useNavigate } from "react-router-dom";
import VoterRegistration from "../components/VoterRegistration";
import { useAuth } from "../context/AuthContext";

export default function RegisterPage() {
  const navigate = useNavigate();
  const { login } = useAuth();

  function handleVerified(result) {
    login({
      accessToken: result.accessToken,
      refreshToken: result.refreshToken,
      voterId: result.voterId,
    });
    navigate("/vote");
  }

  return <VoterRegistration onVerified={handleVerified} />;
}
