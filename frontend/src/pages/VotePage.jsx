import { useAuth } from "../context/AuthContext";
import VotingBooth from "../components/VotingBooth";

export default function VotePage() {
  const { session } = useAuth();
  return <VotingBooth accessToken={session.accessToken} />;
}
