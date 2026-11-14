package pe.edu.unmsm.sayana.hubidentity.validation;

import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class DocumentoValidator {

    private static final Pattern DNI = Pattern.compile("\\d{8}");
    private static final Pattern RUC = Pattern.compile("\\d{11}");
    private static final int[] PESOS = { 5, 4, 3, 2, 7, 6, 5, 4, 3, 2 };
    private static final Set<String> PREFIJOS_RUC = Set.of("10", "20");

    public String validarDni(String valor) {
        if (valor == null || !DNI.matcher(valor.trim()).matches()) {
            return "El DNI debe tener 8 dígitos numéricos";
        }
        if (valor.trim().equals("00000000")) {
            return "El DNI no es válido";
        }
        return null;
    }

    public String validarRuc(String valor) {
        if (valor == null || !RUC.matcher(valor.trim()).matches()) {
            return "El RUC debe tener 11 dígitos numéricos";
        }
        String ruc = valor.trim();
        if (!PREFIJOS_RUC.contains(ruc.substring(0, 2))) {
            return "El RUC debe iniciar con 10 o 20";
        }
        int suma = 0;
        for (int i = 0; i < 10; i++) {
            suma += Character.getNumericValue(ruc.charAt(i)) * PESOS[i];
        }
        int digito = 11 - (suma % 11);
        if (digito == 10) {
            digito = 0;
        } else if (digito == 11) {
            digito = 1;
        }
        if (digito != Character.getNumericValue(ruc.charAt(10))) {
            return "El RUC no es válido";
        }
        return null;
    }
}
