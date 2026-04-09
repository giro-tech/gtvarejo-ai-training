import type { SimulationMode } from "../types";

interface SimulationFormProps {
  mode: SimulationMode;
  setMode: (mode: SimulationMode) => void;
  loanAmount: number;
  setLoanAmount: (v: number) => void;
  targetInstallmentAmount: number;
  setTargetInstallmentAmount: (v: number) => void;
  numberOfInstallments: number;
  setNumberOfInstallments: (v: number) => void;
  customInstallments: boolean;
  setCustomInstallments: (v: boolean) => void;
  isLoading: boolean;
  error: string | null;
  onSimulate: () => void;
}

const PRESET_INSTALLMENTS = [6, 12, 18, 24, 36];

const numberFormat = new Intl.NumberFormat("pt-BR");

function SimulationForm({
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
  onSimulate,
}: SimulationFormProps) {
  const isDisabled =
    isLoading ||
    (mode === "byAmount" && loanAmount < 500) ||
    (mode === "byInstallment" && targetInstallmentAmount < 50) ||
    numberOfInstallments < 1;

  return (
    <div>
      <div
        style={{
          display: "flex",
          background: "#f0f0f0",
          borderRadius: 50,
          padding: 4,
          marginBottom: 28,
        }}
      >
        <button
          type="button"
          onClick={() => setMode("byAmount")}
          style={{
            flex: 1,
            background: mode === "byAmount" ? "#3730a3" : "transparent",
            color: mode === "byAmount" ? "white" : "#666",
            borderRadius: 50,
            fontWeight: mode === "byAmount" ? 600 : 500,
            fontSize: 13,
            padding: "10px 16px",
            border: "none",
            cursor: "pointer",
          }}
        >
          Por valor do empréstimo
        </button>
        <button
          type="button"
          onClick={() => setMode("byInstallment")}
          style={{
            flex: 1,
            background: mode === "byInstallment" ? "#3730a3" : "transparent",
            color: mode === "byInstallment" ? "white" : "#666",
            borderRadius: 50,
            fontWeight: mode === "byInstallment" ? 600 : 500,
            fontSize: 13,
            padding: "10px 16px",
            border: "none",
            cursor: "pointer",
          }}
        >
          Por parcela mensal
        </button>
      </div>

      {mode === "byAmount" ? (
        <div>
          <div style={{ fontSize: 14, color: "#666", fontWeight: 500, marginBottom: 8 }}>
            Quanto você precisa?
          </div>
          <div style={{ display: "flex", alignItems: "baseline" }}>
            <span style={{ fontSize: 16, color: "#999", fontWeight: 500, marginRight: 4 }}>
              R$
            </span>
            <span style={{ fontSize: 40, fontWeight: 800, color: "#1a1a2e" }}>
              {numberFormat.format(loanAmount)}
            </span>
          </div>
          <input
            type="range"
            min={500}
            max={50000}
            step={500}
            value={loanAmount}
            onChange={(e) => setLoanAmount(Number(e.target.value))}
            style={{ accentColor: "#3730a3", width: "100%", marginTop: 12, height: 6 }}
          />
          <div style={{ display: "flex", justifyContent: "space-between", fontSize: 12, color: "#999" }}>
            <span>R$ 500</span>
            <span>R$ 50.000</span>
          </div>
        </div>
      ) : (
        <div>
          <div style={{ fontSize: 14, color: "#666", fontWeight: 500, marginBottom: 8 }}>
            Quanto você pode pagar por mês?
          </div>
          <div style={{ display: "flex", alignItems: "baseline" }}>
            <span style={{ fontSize: 16, color: "#999", fontWeight: 500, marginRight: 4 }}>
              R$
            </span>
            <span style={{ fontSize: 40, fontWeight: 800, color: "#1a1a2e" }}>
              {numberFormat.format(targetInstallmentAmount)}
            </span>
          </div>
          <input
            type="range"
            min={50}
            max={5000}
            step={50}
            value={targetInstallmentAmount}
            onChange={(e) => setTargetInstallmentAmount(Number(e.target.value))}
            style={{ accentColor: "#3730a3", width: "100%", marginTop: 12, height: 6 }}
          />
          <div style={{ display: "flex", justifyContent: "space-between", fontSize: 12, color: "#999" }}>
            <span>R$ 50</span>
            <span>R$ 5.000</span>
          </div>
        </div>
      )}

      <div>
        <div style={{ fontSize: 14, color: "#666", fontWeight: 500, marginTop: 28, marginBottom: 12 }}>
          Em quantas parcelas?
        </div>
        <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
          {PRESET_INSTALLMENTS.map((value) => {
            const isSelected = numberOfInstallments === value && !customInstallments;
            return (
              <button
                key={value}
                type="button"
                onClick={() => {
                  setNumberOfInstallments(value);
                  setCustomInstallments(false);
                }}
                style={{
                  background: isSelected ? "#3730a3" : "white",
                  color: isSelected ? "white" : "#1a1a2e",
                  border: isSelected ? "none" : "1.5px solid #e5e7eb",
                  borderRadius: 50,
                  padding: "10px 20px",
                  fontWeight: isSelected ? 600 : 500,
                  fontSize: 14,
                  cursor: "pointer",
                  boxShadow: isSelected ? "0 2px 12px rgba(55,48,163,0.25)" : "none",
                }}
              >
                {value}x
              </button>
            );
          })}
          {customInstallments ? (
            <input
              type="number"
              min={1}
              max={99}
              value={numberOfInstallments}
              onChange={(e) => {
                const raw = Number(e.target.value);
                const clamped = Math.min(99, Math.max(1, raw));
                setNumberOfInstallments(clamped);
              }}
              style={{
                width: 72,
                background: "#eef2ff",
                border: "2px solid #3730a3",
                borderRadius: 50,
                padding: "8px 16px",
                fontSize: 14,
                fontWeight: 600,
                textAlign: "center",
                color: "#1a1a2e",
                outline: "none",
              }}
            />
          ) : (
            <button
              type="button"
              onClick={() => setCustomInstallments(true)}
              style={{
                background: "white",
                color: "#1a1a2e",
                border: "1.5px solid #e5e7eb",
                borderRadius: 50,
                padding: "10px 20px",
                fontWeight: 500,
                fontSize: 14,
                cursor: "pointer",
              }}
            >
              Outro
            </button>
          )}
        </div>
      </div>

      {error !== null && (
        <div
          style={{
            background: "#fef2f2",
            border: "1px solid #fecaca",
            borderRadius: 12,
            padding: 16,
            marginTop: 20,
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between",
          }}
        >
          <span style={{ fontSize: 14, color: "#dc2626", flex: 1 }}>{error}</span>
          <button
            type="button"
            onClick={onSimulate}
            style={{
              background: "none",
              border: "none",
              color: "#3730a3",
              fontWeight: 600,
              fontSize: 14,
              cursor: "pointer",
              textDecoration: "underline",
            }}
          >
            Tentar novamente
          </button>
        </div>
      )}

      <button
        type="button"
        disabled={isDisabled}
        onClick={isDisabled ? undefined : onSimulate}
        style={{
          marginTop: 24,
          width: "100%",
          padding: 16,
          borderRadius: 50,
          border: "none",
          cursor: isLoading ? "not-allowed" : "pointer",
          background: "linear-gradient(135deg, #3730a3, #6366f1)",
          color: "white",
          fontWeight: 700,
          fontSize: 16,
          boxShadow: "0 4px 24px rgba(55,48,163,0.3)",
          opacity: isLoading ? 0.7 : 1,
        }}
      >
        {isLoading ? "Simulando..." : "Simular agora →"}
      </button>
    </div>
  );
}

export default SimulationForm;
