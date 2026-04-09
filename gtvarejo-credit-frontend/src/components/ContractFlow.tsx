import { useContractForm } from "../hooks/useContractForm";
import Stepper from "./contract/Stepper";
import PersonalDataStep from "./contract/PersonalDataStep";
import ContactStep from "./contract/ContactStep";
import AddressStep from "./contract/AddressStep";
import BankDataStep from "./contract/BankDataStep";
import ConfirmationStep from "./contract/ConfirmationStep";
import SuccessScreen from "./contract/SuccessScreen";

const STEP_LABELS = ["Dados pessoais", "Contato", "Endereço", "Banco", "Confirmação"];

interface ContractFlowProps {
  onBack: () => void;
  onBackToHome: () => void;
}

export default function ContractFlow({ onBack, onBackToHome }: ContractFlowProps) {
  const contract = useContractForm();

  if (contract.isSuccess) {
    return (
      <div
        style={{
          minHeight: "100vh",
          background: "linear-gradient(180deg, #eef2ff 0%, #f8f9fc 50%, #ffffff 100%)",
          display: "flex",
          flexDirection: "column",
          alignItems: "center",
          justifyContent: "center",
          padding: "40px 16px",
        }}
      >
        <div
          style={{
            background: "white",
            borderRadius: 16,
            border: "1px solid #e5e7eb",
            padding: "48px 28px",
            width: "100%",
            maxWidth: 520,
            boxShadow: "0 4px 24px rgba(0,0,0,0.04)",
          }}
        >
          <SuccessScreen onBackToHome={onBackToHome} />
        </div>
      </div>
    );
  }

  const renderStep = () => {
    switch (contract.currentStep) {
      case 0:
        return (
          <PersonalDataStep
            formData={contract.formData}
            updateField={contract.updateField}
            errors={contract.errors}
          />
        );
      case 1:
        return (
          <ContactStep
            formData={contract.formData}
            updateField={contract.updateField}
            errors={contract.errors}
          />
        );
      case 2:
        return (
          <AddressStep
            formData={contract.formData}
            updateField={contract.updateField}
            errors={contract.errors}
          />
        );
      case 3:
        return (
          <BankDataStep
            formData={contract.formData}
            updateField={contract.updateField}
            updateBankAccount={contract.updateBankAccount}
            updatePixKey={contract.updatePixKey}
            errors={contract.errors}
          />
        );
      case 4:
        return (
          <ConfirmationStep
            formData={contract.formData}
            updateField={contract.updateField}
            errors={contract.errors}
            isSubmitting={contract.isSubmitting}
            submitError={contract.submitError}
            onSubmit={contract.submit}
          />
        );
      default:
        return null;
    }
  };

  return (
    <div
      style={{
        minHeight: "100vh",
        background: "linear-gradient(180deg, #eef2ff 0%, #f8f9fc 50%, #ffffff 100%)",
        display: "flex",
        flexDirection: "column",
        alignItems: "center",
        padding: "40px 16px",
        position: "relative",
      }}
    >
      <button
        type="button"
        onClick={contract.currentStep === 0 ? onBack : contract.prevStep}
        style={{
          position: "absolute",
          top: 20,
          left: 20,
          background: "white",
          border: "1px solid #e5e7eb",
          borderRadius: "50%",
          width: 40,
          height: 40,
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          cursor: "pointer",
          boxShadow: "0 2px 8px rgba(0,0,0,0.06)",
        }}
      >
        <svg
          width="18"
          height="18"
          viewBox="0 0 18 18"
          fill="none"
          stroke="#1a1a2e"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="M11 4L6 9L11 14" />
        </svg>
      </button>

      <div
        style={{
          textAlign: "center",
          marginBottom: 24,
          marginTop: 20,
        }}
      >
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
            marginBottom: 16,
          }}
        >
          <span
            style={{
              width: 8,
              height: 8,
              borderRadius: "50%",
              background: "#10b981",
              display: "inline-block",
            }}
          />
          Contratação
        </div>
        <h1
          style={{
            fontSize: 24,
            fontWeight: 800,
            color: "#1a1a2e",
          }}
        >
          Contrate seu crédito
        </h1>
      </div>

      <div
        style={{
          background: "white",
          borderRadius: 16,
          border: "1px solid #e5e7eb",
          padding: "28px 24px",
          width: "100%",
          maxWidth: 520,
          boxShadow: "0 4px 24px rgba(0,0,0,0.04)",
        }}
      >
        <Stepper currentStep={contract.currentStep} steps={STEP_LABELS} />

        {renderStep()}

        {contract.currentStep < 4 && (
          <div
            style={{
              display: "flex",
              gap: 12,
              marginTop: 24,
            }}
          >
            <button
              type="button"
              onClick={contract.currentStep === 0 ? onBack : contract.prevStep}
              style={{
                flex: 1,
                padding: 14,
                borderRadius: 50,
                background: "white",
                color: "#1a1a2e",
                border: "2px solid #e5e7eb",
                fontWeight: 600,
                fontSize: 15,
                cursor: "pointer",
              }}
            >
              Voltar
            </button>
            <button
              type="button"
              onClick={contract.nextStep}
              style={{
                flex: 1,
                padding: 14,
                borderRadius: 50,
                background: "linear-gradient(135deg, #3730a3, #6366f1)",
                color: "white",
                border: "none",
                fontWeight: 600,
                fontSize: 15,
                cursor: "pointer",
                boxShadow: "0 4px 24px rgba(55,48,163,0.3)",
              }}
            >
              Próximo
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
