import { useState, type CSSProperties } from "react";
import type { ContractFormData, PixKeyType, BankDataType } from "../../types";

interface BankDataStepProps {
  formData: ContractFormData;
  updateField: <K extends keyof ContractFormData>(field: K, value: ContractFormData[K]) => void;
  updateBankAccount: (field: string, value: string) => void;
  updatePixKey: (field: string, value: string) => void;
  errors: Record<string, string>;
}

const labelStyle: CSSProperties = {
  fontSize: 13,
  fontWeight: 600,
  color: "#666",
  marginBottom: 6,
  display: "block",
};

const inputStyle: CSSProperties = {
  borderRadius: 12,
  border: "1px solid #e5e7eb",
  padding: 14,
  fontSize: 15,
  width: "100%",
  outline: "none",
  background: "white",
  boxSizing: "border-box",
};

const errorStyle: CSSProperties = {
  color: "#dc2626",
  fontSize: 12,
  marginTop: 4,
};

const PIX_PLACEHOLDERS: Record<PixKeyType, string> = {
  email: "seu@email.com",
  phone: "(00) 00000-0000",
  cpf: "000.000.000-00",
  evp: "Ser\u00e1 gerada automaticamente",
};

const PIX_OPTIONS: { label: string; value: PixKeyType }[] = [
  { label: "Email", value: "email" },
  { label: "Celular", value: "phone" },
  { label: "CPF", value: "cpf" },
  { label: "Aleat\u00f3ria (EVP)", value: "evp" },
];

export default function BankDataStep({
  formData,
  updateField,
  updateBankAccount,
  updatePixKey,
  errors,
}: BankDataStepProps) {
  const [focused, setFocused] = useState<string | null>(null);

  const getInputStyle = (field: string): CSSProperties => ({
    ...inputStyle,
    border: focused === field ? "1px solid #3730a3" : "1px solid #e5e7eb",
  });

  const segmentStyle = (active: boolean): CSSProperties => ({
    background: active ? "#3730a3" : "transparent",
    color: active ? "white" : "#666",
    borderRadius: 50,
    fontWeight: active ? 600 : 400,
    fontSize: 13,
    padding: "10px 16px",
    border: "none",
    cursor: "pointer",
    flex: 1,
    textAlign: "center",
  });

  const smallSegmentStyle = (active: boolean): CSSProperties => ({
    ...segmentStyle(active),
    padding: "8px 14px",
    fontSize: 13,
  });

  const pillStyle = (active: boolean): CSSProperties => ({
    background: active ? "#3730a3" : "white",
    color: active ? "white" : "#1a1a2e",
    border: active ? "none" : "1px solid #e5e7eb",
    borderRadius: 50,
    padding: "8px 16px",
    fontSize: 13,
    fontWeight: active ? 600 : 400,
    cursor: "pointer",
  });

  return (
    <div>
      <h2 style={{ fontSize: 20, fontWeight: 700, marginBottom: 20 }}>Dados banc\u00e1rios</h2>

      <div style={{ display: "flex", background: "#f0f0f0", borderRadius: 50, padding: 4, marginBottom: 24 }}>
        <button
          type="button"
          style={segmentStyle(formData.bankDataType === "account")}
          onClick={() => updateField("bankDataType", "account" as BankDataType)}
        >
          Conta banc\u00e1ria
        </button>
        <button
          type="button"
          style={segmentStyle(formData.bankDataType === "pix")}
          onClick={() => updateField("bankDataType", "pix" as BankDataType)}
        >
          Chave PIX
        </button>
      </div>

      {formData.bankDataType === "account" && (
        <div>
          <div>
            <label style={labelStyle}>Banco</label>
            <input
              type="text"
              placeholder="Nome do banco"
              value={formData.bankAccount.bank}
              onChange={(e) => updateBankAccount("bank", e.target.value)}
              onFocus={() => setFocused("bank")}
              onBlur={() => setFocused(null)}
              style={getInputStyle("bank")}
            />
            {errors.bank && <span style={errorStyle}>{errors.bank}</span>}
          </div>

          <div style={{ display: "flex", gap: 12, marginTop: 16 }}>
            <div style={{ flex: "1 1 100px" }}>
              <label style={labelStyle}>Ag\u00eancia</label>
              <input
                type="text"
                placeholder="0000"
                inputMode="numeric"
                value={formData.bankAccount.agency}
                onChange={(e) => updateBankAccount("agency", e.target.value)}
                onFocus={() => setFocused("agency")}
                onBlur={() => setFocused(null)}
                style={getInputStyle("agency")}
              />
              {errors.agency && <span style={errorStyle}>{errors.agency}</span>}
            </div>
            <div style={{ flex: "1 1 120px" }}>
              <label style={labelStyle}>Conta</label>
              <input
                type="text"
                placeholder="00000"
                inputMode="numeric"
                value={formData.bankAccount.accountNumber}
                onChange={(e) => updateBankAccount("accountNumber", e.target.value)}
                onFocus={() => setFocused("accountNumber")}
                onBlur={() => setFocused(null)}
                style={getInputStyle("accountNumber")}
              />
              {errors.accountNumber && <span style={errorStyle}>{errors.accountNumber}</span>}
            </div>
            <div style={{ flex: "0 0 60px" }}>
              <label style={labelStyle}>D\u00edgito</label>
              <input
                type="text"
                placeholder="0"
                inputMode="numeric"
                value={formData.bankAccount.accountDigit}
                onChange={(e) => updateBankAccount("accountDigit", e.target.value)}
                onFocus={() => setFocused("accountDigit")}
                onBlur={() => setFocused(null)}
                style={getInputStyle("accountDigit")}
              />
              {errors.accountDigit && <span style={errorStyle}>{errors.accountDigit}</span>}
            </div>
          </div>

          <div style={{ marginTop: 16 }}>
            <label style={labelStyle}>Tipo de conta</label>
            <div style={{ display: "flex", background: "#f0f0f0", borderRadius: 50, padding: 4 }}>
              <button
                type="button"
                style={smallSegmentStyle(formData.bankAccount.accountType === "checking")}
                onClick={() => updateBankAccount("accountType", "checking")}
              >
                Corrente
              </button>
              <button
                type="button"
                style={smallSegmentStyle(formData.bankAccount.accountType === "savings")}
                onClick={() => updateBankAccount("accountType", "savings")}
              >
                Poupan\u00e7a
              </button>
            </div>
            {errors.accountType && <span style={errorStyle}>{errors.accountType}</span>}
          </div>
        </div>
      )}

      {formData.bankDataType === "pix" && (
        <div>
          <div>
            <label style={labelStyle}>Tipo de chave</label>
            <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
              {PIX_OPTIONS.map((opt) => (
                <button
                  key={opt.value}
                  type="button"
                  style={pillStyle(formData.pixKey.keyType === opt.value)}
                  onClick={() => updatePixKey("keyType", opt.value)}
                >
                  {opt.label}
                </button>
              ))}
            </div>
            {errors.keyType && <span style={errorStyle}>{errors.keyType}</span>}
          </div>

          <div style={{ marginTop: 16 }}>
            <label style={labelStyle}>Valor da chave</label>
            <input
              type="text"
              placeholder={PIX_PLACEHOLDERS[formData.pixKey.keyType]}
              disabled={formData.pixKey.keyType === "evp"}
              value={formData.pixKey.keyType === "evp" ? "" : formData.pixKey.keyValue}
              onChange={(e) => updatePixKey("keyValue", e.target.value)}
              onFocus={() => setFocused("keyValue")}
              onBlur={() => setFocused(null)}
              style={{
                ...getInputStyle("keyValue"),
                opacity: formData.pixKey.keyType === "evp" ? 0.6 : 1,
                cursor: formData.pixKey.keyType === "evp" ? "not-allowed" : "text",
              }}
            />
            {errors.keyValue && <span style={errorStyle}>{errors.keyValue}</span>}
          </div>
        </div>
      )}
    </div>
  );
}
