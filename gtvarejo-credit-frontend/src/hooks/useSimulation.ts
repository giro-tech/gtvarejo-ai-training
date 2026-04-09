import { useState, useCallback } from "react";
import type {
  SimulationMode,
  SimulatedLoanResponse,
  ReverseSimulationResponse,
} from "../types";

const API_BASE = "http://localhost:8080/api/credit-simulations";

export function useSimulation() {
  const [mode, setModeState] = useState<SimulationMode>("byAmount");
  const [loanAmount, setLoanAmount] = useState(10000);
  const [targetInstallmentAmount, setTargetInstallmentAmount] = useState(500);
  const [numberOfInstallments, setNumberOfInstallments] = useState(12);
  const [customInstallments, setCustomInstallments] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<SimulatedLoanResponse | null>(null);
  const [reverseResult, setReverseResult] =
    useState<ReverseSimulationResponse | null>(null);

  const setMode = useCallback((newMode: SimulationMode) => {
    setModeState(newMode);
    setError(null);
    setResult(null);
    setReverseResult(null);
    if (newMode === "byAmount") {
      setLoanAmount(10000);
    } else {
      setTargetInstallmentAmount(500);
    }
  }, []);

  const simulate = useCallback(async () => {
    setIsLoading(true);
    setError(null);

    const url =
      mode === "byAmount"
        ? `${API_BASE}/simulate`
        : `${API_BASE}/simulate-by-installment`;

    const body =
      mode === "byAmount"
        ? { numberOfInstallments, loanAmount }
        : { numberOfInstallments, targetInstallmentAmount };

    try {
      const response = await fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
      });

      if (!response.ok) {
        let message = "Erro ao simular. Tente novamente.";
        try {
          const problem = await response.json();
          if (response.status === 400 && problem.errors) {
            const fieldErrors = Object.values(problem.errors).join("; ");
            message = `Dados inválidos: ${fieldErrors}`;
          } else if (response.status === 502) {
            message = "Serviço de simulação temporariamente indisponível. Tente novamente em instantes.";
          } else if (problem.detail) {
            message = problem.detail;
          }
        } catch {
          if (response.status >= 500) {
            message = "Erro interno do servidor. Tente novamente em instantes.";
          }
        }
        setError(message);
        return;
      }

      if (mode === "byAmount") {
        const data: SimulatedLoanResponse = await response.json();
        setResult(data);
        setReverseResult(null);
      } else {
        const data: ReverseSimulationResponse = await response.json();
        setReverseResult(data);
        setResult(data.simulation);
      }
    } catch {
      setError("Serviço indisponível. Tente novamente em instantes.");
    } finally {
      setIsLoading(false);
    }
  }, [mode, numberOfInstallments, loanAmount, targetInstallmentAmount]);

  const resetResult = useCallback(() => {
    setResult(null);
    setReverseResult(null);
    setError(null);
  }, []);

  return {
    mode,
    setMode,
    loanAmount,
    setLoanAmount,
    targetInstallmentAmount,
    setTargetInstallmentAmount,
    numberOfInstallments,
    setNumberOfInstallments,
    customInstallments,
    setCustomInstallments,
    isLoading,
    error,
    result,
    reverseResult,
    simulate,
    resetResult,
  };
}
