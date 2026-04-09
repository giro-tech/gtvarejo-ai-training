import type { CSSProperties } from "react";
import type { ContractFormData } from "../../types";
import { formatPhone } from "../../utils/format";

interface ContactStepProps {
  formData: ContractFormData;
  updateField: <K extends keyof ContractFormData>(field: K, value: ContractFormData[K]) => void;
  errors: Record<string, string>;
}

const labelStyle: CSSProperties = {
  fontSize: 13,
  fontWeight: 600,
  color: "#666",
  marginBottom: 6,
  display: "block",
};

const inputBase: CSSProperties = {
  borderRadius: 12,
  border: "1px solid #e5e7eb",
  padding: 14,
  fontSize: 15,
  width: "100%",
  outline: "none",
  boxSizing: "border-box",
};

const errorStyle: CSSProperties = {
  fontSize: 12,
  color: "#dc2626",
  marginTop: 4,
};

function getInputStyle(hasError: boolean): CSSProperties {
  return {
    ...inputBase,
    borderColor: hasError ? "#dc2626" : "#e5e7eb",
  };
}

function ContactStep({ formData, updateField, errors }: ContactStepProps) {
  return (
    <div>
      <h2 style={{ fontSize: 20, fontWeight: 700, marginBottom: 20, color: "#1a1a2e" }}>Dados de contato</h2>

      <div style={{ marginBottom: 16 }}>
        <label style={labelStyle}>Email</label>
        <input
          type="email"
          placeholder="seu@email.com"
          value={formData.email}
          onChange={(e) => updateField("email", e.target.value)}
          style={getInputStyle(!!errors.email)}
          onFocus={(e) => (e.target.style.borderColor = "#3730a3")}
          onBlur={(e) => (e.target.style.borderColor = errors.email ? "#dc2626" : "#e5e7eb")}
        />
        {errors.email && <span style={errorStyle}>{errors.email}</span>}
      </div>

      <div style={{ marginBottom: 16 }}>
        <label style={labelStyle}>Telefone (WhatsApp)</label>
        <input
          type="text"
          placeholder="(00) 00000-0000"
          value={formatPhone(formData.phone)}
          onChange={(e) => updateField("phone", e.target.value.replace(/\D/g, ""))}
          maxLength={15}
          inputMode="tel"
          style={getInputStyle(!!errors.phone)}
          onFocus={(e) => (e.target.style.borderColor = "#3730a3")}
          onBlur={(e) => (e.target.style.borderColor = errors.phone ? "#dc2626" : "#e5e7eb")}
        />
        {errors.phone && <span style={errorStyle}>{errors.phone}</span>}
      </div>
    </div>
  );
}

export default ContactStep;
