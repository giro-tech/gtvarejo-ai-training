import type { CSSProperties } from "react";
import type { ContractFormData } from "../../types";
import { formatCpf } from "../../utils/format";

interface PersonalDataStepProps {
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

function getInputStyle(hasError: boolean, focused: boolean): CSSProperties {
  return {
    ...inputBase,
    borderColor: hasError ? "#dc2626" : focused ? "#3730a3" : "#e5e7eb",
  };
}

function PersonalDataStep({ formData, updateField, errors }: PersonalDataStepProps) {
  return (
    <div>
      <h2 style={{ fontSize: 20, fontWeight: 700, marginBottom: 20, color: "#1a1a2e" }}>Dados pessoais</h2>

      <div style={{ marginBottom: 16 }}>
        <label style={labelStyle}>Nome completo</label>
        <input
          type="text"
          placeholder="Seu nome completo"
          value={formData.fullName}
          onChange={(e) => updateField("fullName", e.target.value)}
          style={getInputStyle(!!errors.fullName, false)}
          onFocus={(e) => (e.target.style.borderColor = "#3730a3")}
          onBlur={(e) => (e.target.style.borderColor = errors.fullName ? "#dc2626" : "#e5e7eb")}
        />
        {errors.fullName && <span style={errorStyle}>{errors.fullName}</span>}
      </div>

      <div style={{ marginBottom: 16 }}>
        <label style={labelStyle}>CPF</label>
        <input
          type="text"
          placeholder="000.000.000-00"
          value={formatCpf(formData.cpf)}
          onChange={(e) => updateField("cpf", e.target.value.replace(/\D/g, ""))}
          maxLength={14}
          inputMode="numeric"
          style={getInputStyle(!!errors.cpf, false)}
          onFocus={(e) => (e.target.style.borderColor = "#3730a3")}
          onBlur={(e) => (e.target.style.borderColor = errors.cpf ? "#dc2626" : "#e5e7eb")}
        />
        {errors.cpf && <span style={errorStyle}>{errors.cpf}</span>}
      </div>

      <div style={{ marginBottom: 16 }}>
        <label style={labelStyle}>Data de nascimento</label>
        <input
          type="date"
          value={formData.birthDate}
          onChange={(e) => updateField("birthDate", e.target.value)}
          style={getInputStyle(!!errors.birthDate, false)}
          onFocus={(e) => (e.target.style.borderColor = "#3730a3")}
          onBlur={(e) => (e.target.style.borderColor = errors.birthDate ? "#dc2626" : "#e5e7eb")}
        />
        {errors.birthDate && <span style={errorStyle}>{errors.birthDate}</span>}
      </div>
    </div>
  );
}

export default PersonalDataStep;
