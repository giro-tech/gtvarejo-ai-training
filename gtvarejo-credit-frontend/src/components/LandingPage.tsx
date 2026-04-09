import React, { useState } from "react";

interface LandingPageProps {
  onSimulate: () => void;
}

const LandingPage: React.FC<LandingPageProps> = ({ onSimulate }) => {
  const [hoveredCard, setHoveredCard] = useState<number | null>(null);

  return (
    <div style={{ fontFamily: "'Inter', sans-serif", color: "#1a1a2e" }}>
      <nav
        style={{
          position: "fixed",
          top: 0,
          width: "100%",
          zIndex: 1000,
          background: "rgba(255,255,255,0.85)",
          backdropFilter: "blur(10px)",
          WebkitBackdropFilter: "blur(10px)",
          borderBottom: "1px solid #f0f0f0",
          boxSizing: "border-box",
        }}
      >
        <div
          style={{
            maxWidth: 1000,
            margin: "0 auto",
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            padding: "16px 24px",
          }}
        >
          <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
            <div
              style={{
                background: "#eef2ff",
                borderRadius: 10,
                width: 36,
                height: 36,
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
              }}
            >
              <span
                style={{
                  fontWeight: 900,
                  fontSize: 18,
                  color: "#3730a3",
                }}
              >
                G
              </span>
            </div>
            <span style={{ fontWeight: 700, fontSize: 18, color: "#1a1a2e" }}>
              GT Varejo
            </span>
          </div>
          <button
            onClick={onSimulate}
            style={{
              background: "#3730a3",
              color: "white",
              border: "none",
              borderRadius: 50,
              padding: "10px 24px",
              fontWeight: 600,
              fontSize: 14,
              cursor: "pointer",
              fontFamily: "'Inter', sans-serif",
            }}
          >
            Simular Agora
          </button>
        </div>
      </nav>

      <section
        style={{
          paddingTop: 120,
          paddingBottom: 80,
          background:
            "linear-gradient(180deg, #ffffff 0%, #eef2ff 30%, #e8f5e9 60%, #ffffff 100%)",
          textAlign: "center",
        }}
      >
        <div style={{ maxWidth: 1000, margin: "0 auto", padding: "0 24px" }}>
          <div
            style={{
              display: "inline-flex",
              alignItems: "center",
              gap: 8,
              background: "white",
              border: "1px solid #e5e7eb",
              borderRadius: 50,
              padding: "8px 20px",
              fontSize: 13,
              color: "#666",
            }}
          >
            <span
              style={{
                width: 8,
                height: 8,
                borderRadius: "50%",
                background: "#3730a3",
                display: "inline-block",
              }}
            />
            Crédito Pessoal para Varejistas
          </div>

          <h1
            style={{
              marginTop: 24,
              fontSize: "clamp(36px, 5vw, 58px)",
              fontWeight: 900,
              color: "#1a1a2e",
              lineHeight: 1.1,
            }}
          >
            Seu negócio vale mais com a
            <br />
            <span
              style={{
                background: "linear-gradient(135deg, #10b981, #059669)",
                WebkitBackgroundClip: "text",
                WebkitTextFillColor: "transparent",
                backgroundClip: "text",
              }}
            >
              GT Varejo
            </span>
          </h1>

          <p
            style={{
              marginTop: 16,
              fontSize: 17,
              color: "#777",
              maxWidth: 520,
              margin: "16px auto 0",
              lineHeight: 1.6,
            }}
          >
            Simule seu crédito em segundos. Sem burocracia, 100% digital e com
            as melhores taxas do mercado.
          </p>

          <div
            style={{
              display: "flex",
              flexDirection: "row",
              gap: 12,
              justifyContent: "center",
              marginTop: 32,
            }}
          >
            <button
              onClick={onSimulate}
              style={{
                background: "linear-gradient(135deg, #3730a3, #6366f1)",
                color: "white",
                border: "none",
                borderRadius: 50,
                padding: "14px 32px",
                fontWeight: 700,
                fontSize: 16,
                boxShadow: "0 4px 24px rgba(55,48,163,0.3)",
                cursor: "pointer",
                fontFamily: "'Inter', sans-serif",
              }}
            >
              Simular Agora →
            </button>
            <button
              style={{
                background: "white",
                color: "#1a1a2e",
                border: "2px solid #e5e7eb",
                borderRadius: 50,
                padding: "14px 32px",
                fontWeight: 600,
                fontSize: 16,
                cursor: "pointer",
                fontFamily: "'Inter', sans-serif",
              }}
            >
              Conhecer mais
            </button>
          </div>

          <div
            style={{
              display: "flex",
              flexDirection: "row",
              gap: 16,
              justifyContent: "center",
              marginTop: 32,
              flexWrap: "wrap",
            }}
          >
            {["Aprovação rápida", "Análise de crédito ágil", "Sem taxas ocultas"].map(
              (text) => (
                <span
                  key={text}
                  style={{
                    display: "inline-flex",
                    alignItems: "center",
                    gap: 6,
                    fontSize: 13,
                    color: "#666",
                  }}
                >
                  <svg width="18" height="18" viewBox="0 0 18 18" fill="none">
                    <circle cx="9" cy="9" r="9" fill="#10b981" />
                    <path
                      d="M5.5 9.5L7.5 11.5L12.5 6.5"
                      stroke="white"
                      strokeWidth="2"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    />
                  </svg>
                  {text}
                </span>
              )
            )}
          </div>
        </div>
      </section>

      <section
        id="advantages"
        style={{
          background: "white",
          padding: "80px 24px",
        }}
      >
        <div style={{ maxWidth: 1000, margin: "0 auto" }}>
          <h2
            style={{
              fontSize: 32,
              fontWeight: 800,
              textAlign: "center",
              color: "#1a1a2e",
            }}
          >
            Vantagens
          </h2>
          <p
            style={{
              fontSize: 16,
              color: "#666",
              textAlign: "center",
              marginTop: 8,
            }}
          >
            Por que escolher a GT Varejo?
          </p>

          <div
            style={{
              display: "flex",
              flexDirection: "row",
              gap: 24,
              marginTop: 48,
              flexWrap: "wrap",
              justifyContent: "center",
            }}
          >
            {[
              {
                icon: (
                  <svg
                    width="24"
                    height="24"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="#3730a3"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  >
                    <circle cx="12" cy="12" r="10" />
                    <path d="M12 6v6l4 2" />
                  </svg>
                ),
                iconBg: "#eef2ff",
                title: "Dinheiro rápido",
                description:
                  "Processo ágil e desburocratizado. Receba o crédito na sua conta em tempo recorde.",
              },
              {
                icon: (
                  <svg
                    width="24"
                    height="24"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="#10b981"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  >
                    <rect x="1" y="4" width="22" height="16" rx="2" />
                    <line x1="1" y1="10" x2="23" y2="10" />
                  </svg>
                ),
                iconBg: "#e8f5e9",
                title: "Taxas justas",
                description:
                  "As melhores taxas do mercado. Economize e invista no crescimento do seu negócio.",
              },
              {
                icon: (
                  <svg
                    width="24"
                    height="24"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="#3730a3"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  >
                    <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
                    <path d="M9 12l2 2 4-4" />
                  </svg>
                ),
                iconBg: "#eef2ff",
                title: "100% seguro",
                description:
                  "Seus dados protegidos com a mais alta tecnologia de segurança e criptografia.",
              },
            ].map((card, index) => (
              <div
                key={card.title}
                onMouseEnter={() => setHoveredCard(index)}
                onMouseLeave={() => setHoveredCard(null)}
                style={{
                  background: "white",
                  borderRadius: 16,
                  border: `1px solid ${hoveredCard === index ? "#c7d2fe" : "#e5e7eb"}`,
                  padding: 32,
                  flex: "1 1 280px",
                  maxWidth: 320,
                  cursor: "pointer",
                  transition: "all 0.3s ease",
                  transform:
                    hoveredCard === index ? "translateY(-4px)" : "translateY(0)",
                  boxShadow:
                    hoveredCard === index
                      ? "0 8px 30px rgba(55,48,163,0.08)"
                      : "none",
                }}
              >
                <div
                  style={{
                    width: 48,
                    height: 48,
                    borderRadius: 12,
                    background: card.iconBg,
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                  }}
                >
                  {card.icon}
                </div>
                <div
                  style={{
                    fontSize: 18,
                    fontWeight: 700,
                    marginTop: 20,
                    color: "#1a1a2e",
                  }}
                >
                  {card.title}
                </div>
                <div
                  style={{
                    fontSize: 14,
                    color: "#666",
                    marginTop: 8,
                    lineHeight: 1.6,
                  }}
                >
                  {card.description}
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section style={{ background: "#f8f9fc", padding: "80px 24px" }}>
        <div style={{ maxWidth: 700, margin: "0 auto" }}>
          <h2
            style={{
              fontSize: 32,
              fontWeight: 800,
              textAlign: "center",
              color: "#1a1a2e",
            }}
          >
            Dúvidas frequentes
          </h2>
          <p
            style={{
              fontSize: 16,
              color: "#666",
              textAlign: "center",
              marginTop: 8,
            }}
          >
            Tudo o que você precisa saber
          </p>

          {[
            {
              question: "O que é crédito pessoal?",
              answer:
                "O crédito pessoal é uma modalidade de empréstimo destinada a pessoas físicas, que podem utilizar o valor para qualquer finalidade, como investir no seu negócio, quitar dívidas ou realizar projetos pessoais.",
            },
            {
              question: "Quem pode contratar?",
              answer:
                "Qualquer pessoa física maior de 18 anos, com CPF regular e renda comprovada pode solicitar o crédito pessoal GT Varejo.",
            },
            {
              question: "Qual a taxa de juros?",
              answer:
                "Nossas taxas são personalizadas de acordo com o perfil de cada cliente. Utilize nosso simulador para conferir as condições disponíveis para você.",
            },
            {
              question: "Quanto tempo leva a aprovação?",
              answer:
                "Nossa análise de crédito é ágil e digital. Em poucos minutos você recebe o resultado da sua simulação e pode prosseguir com a contratação.",
            },
          ].map((item) => (
            <details
              key={item.question}
              style={{
                background: "white",
                borderRadius: 12,
                border: "1px solid #e5e7eb",
                marginTop: 12,
                overflow: "hidden",
              }}
            >
              <summary
                style={{
                  padding: "20px 24px",
                  fontWeight: 600,
                  fontSize: 15,
                  cursor: "pointer",
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "center",
                  listStyle: "none",
                  WebkitAppearance: "none" as React.CSSProperties["WebkitAppearance"],
                }}
              >
                {item.question}
              </summary>
              <div
                style={{
                  padding: "0 24px 20px",
                  fontSize: 14,
                  color: "#666",
                  lineHeight: 1.7,
                }}
              >
                {item.answer}
              </div>
            </details>
          ))}
        </div>
      </section>

      <section
        style={{
          background: "linear-gradient(135deg, #3730a3, #6366f1, #818cf8)",
          position: "relative",
          overflow: "hidden",
        }}
      >
        <div
          style={{
            position: "absolute",
            top: "-50%",
            left: "-20%",
            width: "60%",
            height: "200%",
            background:
              "radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%)",
            pointerEvents: "none",
          }}
        />
        <div
          style={{
            position: "relative",
            zIndex: 1,
            maxWidth: 600,
            margin: "0 auto",
            textAlign: "center",
            padding: "80px 24px",
          }}
        >
          <h2 style={{ fontSize: 32, fontWeight: 800, color: "white" }}>
            Pronto para realizar seus planos?
          </h2>
          <p
            style={{
              fontSize: 16,
              color: "rgba(255,255,255,0.8)",
              marginTop: 12,
            }}
          >
            Faça uma simulação gratuita e descubra as melhores condições para
            você.
          </p>
          <button
            onClick={onSimulate}
            style={{
              background: "white",
              color: "#3730a3",
              border: "none",
              borderRadius: 50,
              padding: "14px 32px",
              fontWeight: 700,
              fontSize: 16,
              boxShadow: "0 4px 24px rgba(0,0,0,0.15)",
              cursor: "pointer",
              marginTop: 32,
              fontFamily: "'Inter', sans-serif",
            }}
          >
            Simular agora
          </button>
        </div>
      </section>

      <footer
        style={{
          background: "#1a1a2e",
          color: "white",
          padding: "60px 24px 30px",
        }}
      >
        <div style={{ maxWidth: 1000, margin: "0 auto" }}>
          <div
            style={{
              display: "flex",
              flexDirection: "row",
              flexWrap: "wrap",
              gap: 60,
            }}
          >
            <div>
              <div
                style={{
                  display: "flex",
                  alignItems: "center",
                  gap: 10,
                  marginBottom: 16,
                }}
              >
                <div
                  style={{
                    background: "#eef2ff",
                    borderRadius: 10,
                    width: 36,
                    height: 36,
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "center",
                  }}
                >
                  <span
                    style={{ fontWeight: 900, fontSize: 18, color: "#3730a3" }}
                  >
                    G
                  </span>
                </div>
                <span style={{ fontWeight: 700, fontSize: 18, color: "white" }}>
                  GT Varejo
                </span>
              </div>
              <p
                style={{
                  fontSize: 14,
                  color: "rgba(255,255,255,0.6)",
                  maxWidth: 280,
                  lineHeight: 1.6,
                }}
              >
                Soluções de crédito pessoal para varejistas. Simples, seguro e
                100% digital.
              </p>
            </div>

            <div>
              <div
                style={{
                  fontSize: 14,
                  fontWeight: 700,
                  marginBottom: 16,
                  color: "rgba(255,255,255,0.9)",
                }}
              >
                Produto
              </div>
              {["Como funciona", "Taxas", "Segurança"].map((link) => (
                <div
                  key={link}
                  style={{
                    fontSize: 14,
                    color: "rgba(255,255,255,0.5)",
                    marginTop: 10,
                    cursor: "pointer",
                  }}
                >
                  {link}
                </div>
              ))}
            </div>

            <div>
              <div
                style={{
                  fontSize: 14,
                  fontWeight: 700,
                  marginBottom: 16,
                  color: "rgba(255,255,255,0.9)",
                }}
              >
                Ajuda
              </div>
              {["Central de ajuda", "Fale conosco", "Política de privacidade"].map(
                (link) => (
                  <div
                    key={link}
                    style={{
                      fontSize: 14,
                      color: "rgba(255,255,255,0.5)",
                      marginTop: 10,
                      cursor: "pointer",
                    }}
                  >
                    {link}
                  </div>
                )
              )}
            </div>
          </div>

          <div
            style={{
              borderTop: "1px solid rgba(255,255,255,0.1)",
              marginTop: 40,
              paddingTop: 20,
              textAlign: "center",
              fontSize: 12,
              color: "rgba(255,255,255,0.4)",
            }}
          >
            &copy; 2025 GT Varejo. Todos os direitos reservados.
          </div>
        </div>
      </footer>
    </div>
  );
};

export default LandingPage;
