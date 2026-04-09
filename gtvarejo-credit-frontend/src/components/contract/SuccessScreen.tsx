interface SuccessScreenProps {
  onBackToHome: () => void;
}

function SuccessScreen({ onBackToHome }: SuccessScreenProps) {
  return (
    <div style={{ textAlign: "center", padding: "40px 20px" }}>
      <div
        style={{
          width: 80,
          height: 80,
          borderRadius: "50%",
          background: "#e8f5e9",
          margin: "0 auto",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
        }}
      >
        <svg width={40} height={40} viewBox="0 0 40 40" fill="none">
          <path d="M8 16L16 24L32 8" stroke="#10b981" strokeWidth={3} strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </div>

      <h2 style={{ fontSize: 24, fontWeight: 800, color: "#1a1a2e", marginTop: 24 }}>
        Contratação realizada!
      </h2>

      <p
        style={{
          fontSize: 15,
          color: "#666",
          lineHeight: 1.6,
          marginTop: 12,
          maxWidth: 380,
          marginLeft: "auto",
          marginRight: "auto",
        }}
      >
        Sua solicitação de crédito foi enviada com sucesso. Em breve você receberá um email com os
        detalhes da contratação.
      </p>

      <div
        style={{
          display: "inline-block",
          background: "#eef2ff",
          borderRadius: 50,
          padding: "6px 16px",
          marginTop: 16,
          fontSize: 13,
          color: "#3730a3",
          fontWeight: 600,
        }}
      >
        Protocolo gerado
      </div>

      <div style={{ marginTop: 32 }}>
        <button
          onClick={onBackToHome}
          style={{
            background: "white",
            color: "#3730a3",
            border: "2px solid #3730a3",
            borderRadius: 50,
            padding: "14px 32px",
            fontWeight: 600,
            fontSize: 15,
            cursor: "pointer",
          }}
        >
          Voltar ao início
        </button>
      </div>
    </div>
  );
}

export default SuccessScreen;
