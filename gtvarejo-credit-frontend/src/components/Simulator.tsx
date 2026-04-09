import { useState, useCallback } from "react";
import { useSimulation } from "../hooks/useSimulation";
import SimulationForm from "./SimulationForm";
import SimulationResult from "./SimulationResult";
import ComparisonCards from "./ComparisonCards";
import type { SavedSimulation } from "../types";

interface SimulatorProps {
  onBack: () => void;
  onContract: () => void;
}

let nextComparisonId = 1;

export default function Simulator({ onBack, onContract }: SimulatorProps) {
  const simulation = useSimulation();
  const [savedSimulations, setSavedSimulations] = useState<SavedSimulation[]>([]);

  const handleAddToComparison = useCallback(() => {
    if (!simulation.result || savedSimulations.length >= 3) return;
    const saved: SavedSimulation = {
      id: nextComparisonId++,
      loanAmount: simulation.result.loanAmount,
      numberOfInstallments: simulation.result.numberOfInstallments,
      firstInstallmentAmount: simulation.result.firstInstallmentAmount,
      debitAmount: simulation.result.debitAmount,
      mode: simulation.mode,
    };
    setSavedSimulations((prev) => [...prev, saved]);
  }, [simulation.result, simulation.mode, savedSimulations.length]);

  const handleClearComparison = useCallback(() => {
    setSavedSimulations([]);
  }, []);

  const handleContract = useCallback(() => {
    if (simulation.result) {
      sessionStorage.setItem("selectedSimulation", JSON.stringify(simulation.result));
      onContract();
    }
  }, [simulation.result, onContract]);

  return (
    <div
      style={{
        minHeight: "100vh",
        background: "linear-gradient(180deg, #eef2ff 0%, #f8f9fc 50%, #ffffff 100%)",
        display: "flex",
        flexDirection: "column",
        alignItems: "center",
        padding: "40px 16px",
        position: "relative",
      }}
    >
      <button
        type="button"
        onClick={onBack}
        style={{
          position: "absolute",
          top: 20,
          left: 20,
          background: "white",
          border: "1px solid #e5e7eb",
          borderRadius: "50%",
          width: 40,
          height: 40,
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          cursor: "pointer",
          boxShadow: "0 2px 8px rgba(0,0,0,0.06)",
        }}
      >
        <svg
          width="18"
          height="18"
          viewBox="0 0 18 18"
          fill="none"
          stroke="#1a1a2e"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="M11 4L6 9L11 14" />
        </svg>
      </button>

      <div
        style={{
          textAlign: "center",
          marginBottom: 24,
          marginTop: 20,
        }}
      >
        <div
          style={{
            display: "inline-flex",
            alignItems: "center",
            gap: 8,
            background: "white",
            border: "1px solid #e5e7eb",
            borderRadius: 50,
            padding: "8px 20px",
            fontSize: 13,
            color: "#666",
            marginBottom: 16,
          }}
        >
          <span
            style={{
              width: 8,
              height: 8,
              borderRadius: "50%",
              background: "#3730a3",
              display: "inline-block",
            }}
          />
          GT Varejo
        </div>
        <h1
          style={{
            fontSize: 28,
            fontWeight: 800,
            color: "#1a1a2e",
          }}
        >
          Simulação de crédito pessoal
        </h1>
      </div>

      <div
        style={{
          background: "white",
          borderRadius: 16,
          border: "1px solid #e5e7eb",
          padding: "32px 28px",
          width: "100%",
          maxWidth: 520,
          boxShadow: "0 4px 24px rgba(0,0,0,0.04)",
        }}
      >
        {simulation.result ? (
          <SimulationResult
            result={simulation.result}
            reverseResult={simulation.reverseResult}
            onNewSimulation={simulation.resetResult}
            onAddToComparison={handleAddToComparison}
            onContract={handleContract}
            comparisonCount={savedSimulations.length}
          />
        ) : (
          <SimulationForm
            mode={simulation.mode}
            setMode={simulation.setMode}
            loanAmount={simulation.loanAmount}
            setLoanAmount={simulation.setLoanAmount}
            targetInstallmentAmount={simulation.targetInstallmentAmount}
            setTargetInstallmentAmount={simulation.setTargetInstallmentAmount}
            numberOfInstallments={simulation.numberOfInstallments}
            setNumberOfInstallments={simulation.setNumberOfInstallments}
            customInstallments={simulation.customInstallments}
            setCustomInstallments={simulation.setCustomInstallments}
            isLoading={simulation.isLoading}
            error={simulation.error}
            onSimulate={simulation.simulate}
          />
        )}
      </div>

      {savedSimulations.length > 0 && (
        <div
          style={{
            width: "100%",
            maxWidth: 520,
            marginTop: 24,
          }}
        >
          <ComparisonCards
            savedSimulations={savedSimulations}
            onClear={handleClearComparison}
          />
        </div>
      )}
    </div>
  );
}
