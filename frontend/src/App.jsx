import { Routes, Route } from "react-router-dom";
import NavBar from "./components/NavBar";
import ProtectedRoute from "./components/ProtectedRoute";
import LandingPage from "./pages/LandingPage";
import RegisterPage from "./pages/RegisterPage";
import VotePage from "./pages/VotePage";
import ResultsPage from "./pages/ResultsPage";
import AdminCreatePollPage from "./pages/AdminCreatePollPage";

export default function App() {
  return (
    <div className="app">
      <NavBar />
      <main className="app__main">
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route
            path="/vote"
            element={
              <ProtectedRoute>
                <VotePage />
              </ProtectedRoute>
            }
          />
          <Route path="/results/:pollId" element={<ResultsPage />} />
          <Route path="/admin/new-poll" element={<AdminCreatePollPage />} />
        </Routes>
      </main>
    </div>
  );
}
