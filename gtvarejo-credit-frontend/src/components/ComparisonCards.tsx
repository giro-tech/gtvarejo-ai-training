import type { SavedSimulation } from "../types";
import { formatCurrency } from "../utils/format";

interface ComparisonCardsProps {
  savedSimulations: SavedSimulation[];
  onClear: () => void;
}

function ComparisonCards({ savedSimulations, onClear }: ComparisonCardsProps) {
  const lowestDebitId = savedSimulations.reduce(
    (minId, sim) => {
      const current = savedSimulations.find((s) => s.id === minId);
      return current && current.debitAmount <= sim.debitAmount ? minId : sim.id;
    },
    savedSimulations[0]?.id ?? -1
  );

  return (
    <div style={{ animation: "fadeSlideUp 0.3s ease-out" }}>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          marginBottom: 16,
        }}
      >
        <div style={{ display: "flex", alignItems: "center" }}>
          <span style={{ fontSize: 16, fontWeight: 700, color: "#1a1a2e" }}>
            Comparação
          </span>
          <span style={{ fontSize: 13, color: "#999", marginLeft: 8 }}>
            ({savedSimulations.length}/3)
          </span>
        </div>
        <button
          onClick={onClear}
          style={{
            background: "none",
            border: "none",
            color: "#dc2626",
            fontSize: 13,
            fontWeight: 600,
            cursor: "pointer",
            textDecoration: "underline",
          }}
        >
          Limpar comparação
        </button>
      </div>

      <div style={{ display: "flex", gap: 12, flexWrap: "wrap" }}>
        {savedSimulations.map((sim) => {
          const isLowest = sim.id === lowestDebitId;

          return (
            <div
              key={sim.id}
              style={{
                flex: "1 1 140px",
                minWidth: 140,
                background: "#f8f9fc",
                border: `2px solid ${isLowest ? "#10b981" : "#eef2ff"}`,
                borderRadius: 12,
                padding: 16,
                position: "relative",
              }}
            >
              {isLowest && (
                <span
                  style={{
                    position: "absolute",
                    top: 8,
                    right: 8,
                    fontSize: 10,
                    fontWeight: 700,
                    color: "#10b981",
                    background: "#e8f5e9",
                    borderRadius: 50,
                    padding: "2px 8px",
                  }}
                >
                  Menor custo
                </span>
              )}

              <span
                style={{
                  fontSize: 10,
                  fontWeight: 600,
                  color: "#3730a3",
                  background: "#eef2ff",
                  borderRadius: 50,
                  padding: "2px 8px",
                  marginBottom: 8,
                  display: "inline-block",
                }}
              >
                {sim.mode === "byAmount" ? "Por valor" : "Por parcela"}
              </span>

              <div>
                <div
                  style={{
                    fontSize: 11,
                    color: "#999",
                    textTransform: "uppercase",
                    fontWeight: 600,
                    letterSpacing: 0.5,
                  }}
                >
                  Valor
                </div>
                <div
                  style={{
                    fontSize: 15,
                    fontWeight: 700,
                    color: "#1a1a2e",
                    marginTop: 2,
                  }}
                >
                  {formatCurrency(sim.loanAmount)}
                </div>
              </div>

              <div style={{ marginTop: 12 }}>
                <div
                  style={{
                    fontSize: 11,
                    color: "#999",
                    textTransform: "uppercase",
                    fontWeight: 600,
                    letterSpacing: 0.5,
                  }}
                >
                  Parcelas
                </div>
                <div
                  style={{
                    fontSize: 15,
                    fontWeight: 700,
                    color: "#1a1a2e",
                    marginTop: 2,
                  }}
                >
                  {sim.numberOfInstallments}x
                </div>
              </div>

              <div style={{ marginTop: 12 }}>
                <div
                  style={{
                    fontSize: 11,
                    color: "#999",
                    textTransform: "uppercase",
                    fontWeight: 600,
                    letterSpacing: 0.5,
                  }}
                >
                  Parcela
                </div>
                <div
                  style={{
                    fontSize: 15,
                    fontWeight: 700,
                    color: "#1a1a2e",
                    marginTop: 2,
                  }}
                >
                  {formatCurrency(sim.firstInstallmentAmount)}
                </div>
              </div>

              <div style={{ marginTop: 12 }}>
                <div
                  style={{
                    fontSize: 11,
                    color: "#999",
                    textTransform: "uppercase",
                    fontWeight: 600,
                    letterSpacing: 0.5,
                  }}
                >
                  Total pago
                </div>
                <div
                  style={{
                    fontSize: 15,
                    fontWeight: 700,
                    color: "#1a1a2e",
                    marginTop: 2,
                  }}
                >
                  {formatCurrency(sim.debitAmount)}
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export default ComparisonCards;
