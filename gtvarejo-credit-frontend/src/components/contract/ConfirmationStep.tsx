import type { CSSProperties } from "react";
import type { ContractFormData } from "../../types";
import { formatCurrency } from "../../utils/format";

interface ConfirmationStepProps {
  formData: ContractFormData;
  updateField: <K extends keyof ContractFormData>(field: K, value: ContractFormData[K]) => void;
  errors: Record<string, string>;
  isSubmitting: boolean;
  submitError: string | null;
  onSubmit: () => void;
}

const cardStyle: CSSProperties = {
  background: "#f8f9fc",
  border: "1px solid #eef2ff",
  borderRadius: 12,
  padding: 16,
  marginBottom: 12,
};

const cardTitleStyle: CSSProperties = {
  fontSize: 13,
  fontWeight: 700,
  color: "#3730a3",
  textTransform: "uppercase",
  letterSpacing: 0.5,
  marginBottom: 8,
};

const fieldRowStyle: CSSProperties = {
  display: "flex",
  justifyContent: "space-between",
  padding: "4px 0",
};

const fieldLabelStyle: CSSProperties = {
  fontSize: 13,
  color: "#999",
};

const fieldValueStyle: CSSProperties = {
  fontSize: 13,
  fontWeight: 600,
  color: "#1a1a2e",
};

function maskCpf(cpf: string): string {
  const digits = cpf.replace(/\D/g, "");
  if (digits.length < 11) return cpf;
  return `${digits.slice(0, 3)}.***.*${digits.slice(8, 9)}*-${digits.slice(9)}`;
}

function maskPhone(phone: string): string {
  const digits = phone.replace(/\D/g, "");
  if (digits.length < 10) return phone;
  return `(${digits.slice(0, 2)}) *****-${digits.slice(digits.length - 4)}`;
}

function formatBirthDate(date: string): string {
  if (!date) return "";
  const parts = date.split("-");
  if (parts.length !== 3) return date;
  return `${parts[2]}/${parts[1]}/${parts[0]}`;
}

function formatAccountType(type: string): string {
  return type === "checking" ? "Corrente" : "Poupança";
}

function formatPixKeyType(type: string): string {
  const map: Record<string, string> = {
    email: "E-mail",
    phone: "Telefone",
    cpf: "CPF",
    evp: "Chave aleatória",
  };
  return map[type] || type;
}

function ConfirmationStep({
  formData,
  updateField,
  errors,
  isSubmitting,
  submitError,
  onSubmit,
}: ConfirmationStepProps) {
  const storedSim = sessionStorage.getItem("selectedSimulation");
  const simulation = storedSim ? JSON.parse(storedSim) : null;

  const address = [
    formData.street,
    formData.number,
    formData.complement ? `- ${formData.complement}` : "",
    formData.neighborhood ? `, ${formData.neighborhood}` : "",
    formData.city && formData.state ? `, ${formData.city}/${formData.state}` : "",
  ]
    .filter(Boolean)
    .join(" ");

  return (
    <div>
      <h2 style={{ fontSize: 20, fontWeight: 700, marginBottom: 20, color: "#1a1a2e" }}>
        Confirmação
      </h2>

      {simulation && (
        <div
          style={{
            background: "linear-gradient(135deg, #3730a3, #6366f1)",
            borderRadius: 12,
            padding: 16,
            marginBottom: 16,
            color: "white",
          }}
        >
          <div style={cardTitleStyle as CSSProperties}>
            <span style={{ color: "rgba(255,255,255,0.9)" }}>Simulação</span>
          </div>
          <div style={{ display: "flex", justifyContent: "space-between", padding: "4px 0" }}>
            <span style={{ fontSize: 13, color: "rgba(255,255,255,0.7)" }}>Valor do empréstimo</span>
            <span style={{ fontSize: 13, fontWeight: 700, color: "white" }}>
              {formatCurrency(simulation.loanAmount)}
            </span>
          </div>
          <div style={{ display: "flex", justifyContent: "space-between", padding: "4px 0" }}>
            <span style={{ fontSize: 13, color: "rgba(255,255,255,0.7)" }}>Parcelas</span>
            <span style={{ fontSize: 13, fontWeight: 700, color: "white" }}>
              {simulation.numberOfInstallments}x
            </span>
          </div>
          <div style={{ display: "flex", justifyContent: "space-between", padding: "4px 0" }}>
            <span style={{ fontSize: 13, color: "rgba(255,255,255,0.7)" }}>Parcela mensal</span>
            <span style={{ fontSize: 13, fontWeight: 700, color: "white" }}>
              {formatCurrency(simulation.firstInstallmentAmount)}
            </span>
          </div>
        </div>
      )}

      <div style={cardStyle}>
        <div style={cardTitleStyle}>Dados pessoais</div>
        <div style={fieldRowStyle}>
          <span style={fieldLabelStyle}>Nome</span>
          <span style={fieldValueStyle}>{formData.fullName}</span>
        </div>
        <div style={fieldRowStyle}>
          <span style={fieldLabelStyle}>CPF</span>
          <span style={fieldValueStyle}>{maskCpf(formData.cpf)}</span>
        </div>
        <div style={fieldRowStyle}>
          <span style={fieldLabelStyle}>Nascimento</span>
          <span style={fieldValueStyle}>{formatBirthDate(formData.birthDate)}</span>
        </div>
      </div>

      <div style={cardStyle}>
        <div style={cardTitleStyle}>Contato</div>
        <div style={fieldRowStyle}>
          <span style={fieldLabelStyle}>Email</span>
          <span style={fieldValueStyle}>{formData.email}</span>
        </div>
        <div style={fieldRowStyle}>
          <span style={fieldLabelStyle}>Telefone</span>
          <span style={fieldValueStyle}>{maskPhone(formData.phone)}</span>
        </div>
      </div>

      <div style={cardStyle}>
        <div style={cardTitleStyle}>Endereço</div>
        <div style={fieldRowStyle}>
          <span style={fieldLabelStyle}>Endereço</span>
          <span style={fieldValueStyle}>{address}</span>
        </div>
      </div>

      <div style={cardStyle}>
        <div style={cardTitleStyle}>Dados bancários</div>
        {formData.bankDataType === "account" ? (
          <>
            <div style={fieldRowStyle}>
              <span style={fieldLabelStyle}>Banco</span>
              <span style={fieldValueStyle}>{formData.bankAccount.bank}</span>
            </div>
            <div style={fieldRowStyle}>
              <span style={fieldLabelStyle}>Agência</span>
              <span style={fieldValueStyle}>{formData.bankAccount.agency}</span>
            </div>
            <div style={fieldRowStyle}>
              <span style={fieldLabelStyle}>Conta-Dígito</span>
              <span style={fieldValueStyle}>
                {formData.bankAccount.accountNumber}-{formData.bankAccount.accountDigit}
              </span>
            </div>
            <div style={fieldRowStyle}>
              <span style={fieldLabelStyle}>Tipo</span>
              <span style={fieldValueStyle}>
                {formatAccountType(formData.bankAccount.accountType)}
              </span>
            </div>
          </>
        ) : (
          <>
            <div style={fieldRowStyle}>
              <span style={fieldLabelStyle}>Tipo de chave</span>
              <span style={fieldValueStyle}>{formatPixKeyType(formData.pixKey.keyType)}</span>
            </div>
            <div style={fieldRowStyle}>
              <span style={fieldLabelStyle}>Valor</span>
              <span style={fieldValueStyle}>{formData.pixKey.keyValue}</span>
            </div>
          </>
        )}
      </div>

      <div style={{ marginTop: 20 }}>
        <label style={{ display: "flex", alignItems: "flex-start", gap: 10, cursor: "pointer" }}>
          <input
            type="checkbox"
            checked={formData.acceptedTerms}
            onChange={(e) => updateField("acceptedTerms", e.target.checked)}
            style={{
              width: 20,
              height: 20,
              accentColor: "#3730a3",
              flexShrink: 0,
              marginTop: 2,
            }}
          />
          <span style={{ fontSize: 13, color: "#666", lineHeight: 1.5 }}>
            Li e aceito os termos e condições de contratação do crédito pessoal GT Varejo.
          </span>
        </label>
        {errors.acceptedTerms && (
          <span style={{ fontSize: 12, color: "#dc2626", marginTop: 4, display: "block" }}>
            {errors.acceptedTerms}
          </span>
        )}
      </div>

      {submitError && (
        <div
          style={{
            background: "#fef2f2",
            border: "1px solid #fecaca",
            borderRadius: 12,
            padding: 16,
            marginTop: 16,
            textAlign: "center",
          }}
        >
          <span style={{ fontSize: 14, color: "#dc2626" }}>{submitError}</span>
          <br />
          <span
            onClick={onSubmit}
            style={{
              fontSize: 13,
              color: "#3730a3",
              cursor: "pointer",
              textDecoration: "underline",
              marginTop: 8,
              display: "inline-block",
            }}
          >
            Tentar novamente
          </span>
        </div>
      )}

      <button
        onClick={onSubmit}
        disabled={isSubmitting}
        style={{
          marginTop: 20,
          width: "100%",
          padding: 16,
          borderRadius: 50,
          border: "none",
          background: "linear-gradient(135deg, #3730a3, #6366f1)",
          color: "white",
          fontWeight: 700,
          fontSize: 16,
          boxShadow: "0 4px 24px rgba(55,48,163,0.3)",
          opacity: isSubmitting ? 0.7 : 1,
          cursor: isSubmitting ? "not-allowed" : "pointer",
        }}
      >
        {isSubmitting ? "Contratando..." : "Contratar agora"}
      </button>
    </div>
  );
}

export default ConfirmationStep;
