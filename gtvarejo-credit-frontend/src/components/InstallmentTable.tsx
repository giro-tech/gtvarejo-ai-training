import { useState } from "react";
import type { SimulatedLoanInstallment } from "../types";
import { formatCurrency } from "../utils/format";

interface InstallmentTableProps {
  installments: SimulatedLoanInstallment[];
}

function InstallmentTable({ installments }: InstallmentTableProps) {
  const [open, setOpen] = useState(false);

  return (
    <details
      open={open || undefined}
      onToggle={(e) => setOpen((e.target as HTMLDetailsElement).open)}
    >
      <summary
        style={{
          fontWeight: 600,
          color: "#1a1a2e",
          cursor: "pointer",
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          padding: "12px 0",
          listStyle: "none",
        }}
      >
        <span>Ver cronograma de parcelas</span>
        <svg
          width="16"
          height="16"
          viewBox="0 0 16 16"
          fill="none"
          style={{
            transform: open ? "rotate(90deg)" : "rotate(0deg)",
            transition: "transform 0.2s ease",
          }}
        >
          <path
            d="M6 4L10 8L6 12"
            stroke="#1a1a2e"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      </summary>

      <div
        style={{
          maxHeight: "240px",
          overflowY: "auto",
          border: "1px solid #e5e7eb",
          borderRadius: "12px",
        }}
      >
        <table style={{ width: "100%", borderCollapse: "collapse" }}>
          <thead>
            <tr>
              {["#", "Parcela", "Amortização", "Juros", "Saldo devedor"].map(
                (header) => (
                  <th
                    key={header}
                    style={{
                      position: "sticky",
                      top: 0,
                      background: "#f8f9fc",
                      fontSize: "11px",
                      textTransform: "uppercase",
                      color: "#999",
                      padding: "8px 12px",
                      textAlign: "left",
                    }}
                  >
                    {header}
                  </th>
                )
              )}
            </tr>
          </thead>
          <tbody>
            {installments.map((installment, index) => (
              <tr
                key={installment.installmentNumber}
                style={{
                  background: index % 2 === 1 ? "#fafbfd" : "transparent",
                }}
              >
                <td style={{ fontSize: "12px", color: "#1a1a2e", padding: "8px 12px" }}>
                  {installment.installmentNumber}
                </td>
                <td style={{ fontSize: "12px", color: "#1a1a2e", padding: "8px 12px" }}>
                  {formatCurrency(installment.installmentAmount)}
                </td>
                <td style={{ fontSize: "12px", color: "#1a1a2e", padding: "8px 12px" }}>
                  {formatCurrency(installment.amortizedCapital)}
                </td>
                <td style={{ fontSize: "12px", color: "#1a1a2e", padding: "8px 12px" }}>
                  {formatCurrency(installment.taxAmount)}
                </td>
                <td style={{ fontSize: "12px", color: "#1a1a2e", padding: "8px 12px" }}>
                  {formatCurrency(installment.outstandingBalance)}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </details>
  );
}

export default InstallmentTable;
