import { useState, type CSSProperties } from "react";
import type { ContractFormData } from "../../types";

interface AddressStepProps {
  formData: ContractFormData;
  updateField: <K extends keyof ContractFormData>(field: K, value: ContractFormData[K]) => void;
  errors: Record<string, string>;
}

const UF_LIST = [
  "AC","AL","AM","AP","BA","CE","DF","ES","GO","MA","MG","MS","MT",
  "PA","PB","PE","PI","PR","RJ","RN","RO","RR","RS","SC","SE","SP","TO",
] as const;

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

export default function AddressStep({ formData, updateField, errors }: AddressStepProps) {
  const [focused, setFocused] = useState<string | null>(null);

  const getInputStyle = (field: string): CSSProperties => ({
    ...inputStyle,
    border: focused === field ? "1px solid #3730a3" : "1px solid #e5e7eb",
  });

  return (
    <div>
      <h2 style={{ fontSize: 20, fontWeight: 700, marginBottom: 20 }}>Endere\u00e7o</h2>

      <div>
        <label style={labelStyle}>Rua</label>
        <input
          type="text"
          placeholder="Nome da rua"
          value={formData.street}
          onChange={(e) => updateField("street", e.target.value)}
          onFocus={() => setFocused("street")}
          onBlur={() => setFocused(null)}
          style={getInputStyle("street")}
        />
        {errors.street && <span style={errorStyle}>{errors.street}</span>}
      </div>

      <div style={{ display: "flex", gap: 12, marginTop: 16 }}>
        <div style={{ flex: "0 0 100px" }}>
          <label style={labelStyle}>N\u00famero</label>
          <input
            type="text"
            placeholder="N\u00ba"
            inputMode="numeric"
            value={formData.number}
            onChange={(e) => updateField("number", e.target.value)}
            onFocus={() => setFocused("number")}
            onBlur={() => setFocused(null)}
            style={getInputStyle("number")}
          />
          {errors.number && <span style={errorStyle}>{errors.number}</span>}
        </div>
        <div style={{ flex: 1 }}>
          <label style={labelStyle}>Complemento</label>
          <input
            type="text"
            placeholder="Apto, bloco..."
            value={formData.complement}
            onChange={(e) => updateField("complement", e.target.value)}
            onFocus={() => setFocused("complement")}
            onBlur={() => setFocused(null)}
            style={getInputStyle("complement")}
          />
          {errors.complement && <span style={errorStyle}>{errors.complement}</span>}
        </div>
      </div>

      <div style={{ marginTop: 16 }}>
        <label style={labelStyle}>Bairro</label>
        <input
          type="text"
          placeholder="Bairro"
          value={formData.neighborhood}
          onChange={(e) => updateField("neighborhood", e.target.value)}
          onFocus={() => setFocused("neighborhood")}
          onBlur={() => setFocused(null)}
          style={getInputStyle("neighborhood")}
        />
        {errors.neighborhood && <span style={errorStyle}>{errors.neighborhood}</span>}
      </div>

      <div style={{ display: "flex", gap: 12, marginTop: 16 }}>
        <div style={{ flex: 1 }}>
          <label style={labelStyle}>Cidade</label>
          <input
            type="text"
            placeholder="Cidade"
            value={formData.city}
            onChange={(e) => updateField("city", e.target.value)}
            onFocus={() => setFocused("city")}
            onBlur={() => setFocused(null)}
            style={getInputStyle("city")}
          />
          {errors.city && <span style={errorStyle}>{errors.city}</span>}
        </div>
        <div style={{ flex: "0 0 120px" }}>
          <label style={labelStyle}>Estado</label>
          <select
            value={formData.state}
            onChange={(e) => updateField("state", e.target.value)}
            onFocus={() => setFocused("state")}
            onBlur={() => setFocused(null)}
            style={{
              ...getInputStyle("state"),
              appearance: "none",
              backgroundImage: "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23666' d='M6 8L1 3h10z'/%3E%3C/svg%3E\")",
              backgroundRepeat: "no-repeat",
              backgroundPosition: "right 14px center",
              paddingRight: 36,
            }}
          >
            <option value="" disabled>UF</option>
            {UF_LIST.map((uf) => (
              <option key={uf} value={uf}>{uf}</option>
            ))}
          </select>
          {errors.state && <span style={errorStyle}>{errors.state}</span>}
        </div>
      </div>
    </div>
  );
}
