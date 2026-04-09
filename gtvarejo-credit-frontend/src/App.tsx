import { useState } from "react";
import LandingPage from "./components/LandingPage";
import Simulator from "./components/Simulator";
import ContractFlow from "./components/ContractFlow";

type AppView = "landing" | "simulator" | "contract";

export default function App() {
  const [view, setView] = useState<AppView>("landing");

  if (view === "contract") {
    return (
      <ContractFlow
        onBack={() => setView("simulator")}
        onBackToHome={() => setView("landing")}
      />
    );
  }

  if (view === "simulator") {
    return (
      <Simulator
        onBack={() => setView("landing")}
        onContract={() => setView("contract")}
      />
    );
  }

  return <LandingPage onSimulate={() => setView("simulator")} />;
}
