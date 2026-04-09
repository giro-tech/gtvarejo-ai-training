import type { SimulatedLoanResponse, ReverseSimulationResponse } from "../types";
import { formatCurrency, formatPercent } from "../utils/format";
import InstallmentTable from "./InstallmentTable";

interface SimulationResultProps {
  result: SimulatedLoanResponse;
  reverseResult: ReverseSimulationResponse | null;
  onNewSimulation: () => void;
  onAddToComparison: () => void;
  onContract: () => void;
  comparisonCount: number;
}

function SimulationResult({ result, reverseResult, onNewSimulation, onAddToComparison, onContract, comparisonCount }: SimulationResultProps) {
  const metrics = [
    { label: "Taxa mensal", value: formatPercent(result.loanMonthlyTax * 100) },
    { label: "Taxa anual", value: formatPercent(result.loanYearlyTax * 100) },
    { label: "CET mensal", value: formatPercent(result.effectiveMonthlyCost * 100) },
    { label: "Total pago", value: formatCurrency(result.debitAmount) },
  ];

  return (
    <div style={{ animation: "fadeSlideUp 0.4s ease-out" }}>
      <style>{`@keyframes fadeSlideUp { from { opacity: 0; transform: translateY(16px); } to { opacity: 1; transform: translateY(0); } }`}</style>

      {reverseResult !== null && (
        <div
          style={{
            background: "#eef2ff",
            borderRadius: 12,
            padding: "16px 20px",
            marginBottom: 20,
            textAlign: "center",
          }}
        >
          <div style={{ fontSize: 13, color: "#666", fontWeight: 500 }}>
            Valor liberado estimado
          </div>
          <div style={{ fontSize: 22, fontWeight: 800, color: "#1a1a2e", marginTop: 4 }}>
            {formatCurrency(reverseResult.loanAmount)}
          </div>
        </div>
      )}

      <div
        style={{
          background: "linear-gradient(135deg, #3730a3, #6366f1, #818cf8)",
          borderRadius: 16,
          padding: "28px 24px",
          textAlign: "center",
          marginBottom: 20,
        }}
      >
        <div style={{ fontSize: 13, color: "rgba(255,255,255,0.7)" }}>Parcela mensal</div>
        <div style={{ fontSize: 46, fontWeight: 800, color: "white", marginTop: 4 }}>
          {formatCurrency(result.firstInstallmentAmount)}
        </div>
        <div style={{ fontSize: 14, color: "rgba(255,255,255,0.6)", marginTop: 8 }}>
          {result.numberOfInstallments}x de {formatCurrency(result.firstInstallmentAmount)}
        </div>
      </div>

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "1fr 1fr",
          gap: 12,
          marginBottom: 20,
        }}
      >
        {metrics.map((metric) => (
          <div
            key={metric.label}
            style={{
              background: "#f8f9fc",
              border: "1px solid #eef2ff",
              borderRadius: 12,
              padding: 16,
            }}
          >
            <div
              style={{
                fontSize: 11,
                textTransform: "uppercase",
                color: "#999",
                fontWeight: 600,
                letterSpacing: "0.5px",
              }}
            >
              {metric.label}
            </div>
            <div style={{ fontSize: 20, fontWeight: 700, color: "#1a1a2e", marginTop: 6 }}>
              {metric.value}
            </div>
          </div>
        ))}
      </div>

      <InstallmentTable installments={result.installments} />

      <button
        type="button"
        disabled={comparisonCount >= 3}
        onClick={comparisonCount < 3 ? onAddToComparison : undefined}
        style={{
          width: "100%",
          borderRadius: 50,
          background: "#eef2ff",
          color: "#3730a3",
          border: "2px solid #c7d2fe",
          padding: 14,
          fontWeight: 600,
          fontSize: 15,
          cursor: comparisonCount < 3 ? "pointer" : "not-allowed",
          marginTop: 12,
          opacity: comparisonCount >= 3 ? 0.5 : 1,
        }}
      >
        {comparisonCount < 3
          ? `+ Adicionar à comparação (${comparisonCount}/3)`
          : "Limite de comparações atingido (3/3)"}
      </button>

      <button
        type="button"
        onClick={onContract}
        style={{
          width: "100%",
          borderRadius: 50,
          background: "linear-gradient(135deg, #3730a3, #6366f1)",
          color: "white",
          border: "none",
          padding: 16,
          fontWeight: 700,
          fontSize: 16,
          cursor: "pointer",
          marginTop: 16,
          boxShadow: "0 4px 24px rgba(55,48,163,0.3)",
        }}
      >
        Contratar →
      </button>

      <button
        type="button"
        onClick={onNewSimulation}
        style={{
          width: "100%",
          borderRadius: 50,
          background: "white",
          color: "#1a1a2e",
          border: "2px solid #e5e7eb",
          padding: 14,
          fontWeight: 600,
          fontSize: 15,
          cursor: "pointer",
          marginTop: 12,
        }}
      >
        Nova simulação
      </button>
    </div>
  );
}

export default SimulationResult;
