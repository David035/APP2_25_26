package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigInteger;


public class MainActivity extends AppCompatActivity {
    private static final int MAX_DIGITS = 5;

    private EditText et1;
    private EditText et2;
    private RadioGroup rgOperacionsTop;
    private RadioGroup rgOperacionsBottom;
    private TextView tv1;
    private TextView tv2;
    private boolean canviIntern;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        et1 = findViewById(R.id.PrimerNombre);
        et2 = findViewById(R.id.SegonNombre);
        rgOperacionsTop = findViewById(R.id.rgOperacionsTop);
        rgOperacionsBottom = findViewById(R.id.rgOperacionsBottom);
        tv1 = findViewById(R.id.textView2);
        tv2 = findViewById(R.id.textView3);

        configurarSeleccioUnica();
    }

    // Metode principal: valida entrades, detecta operacio seleccionada i calcula el resultat.
    public void calcularResultat(View view) {
        String valor1 = et1.getText().toString().trim();
        String valor2 = et2.getText().toString().trim();

        if (valor1.isEmpty() || valor2.isEmpty()) {
            mostrarError(getString(R.string.error_camps_obligatoris));
            return;
        }

        if (!esEnterValid(valor1) || !esEnterValid(valor2)) {
            mostrarError(getString(R.string.error_format_enter));
            return;
        }

        if (!teMaximCincDigits(valor1) || !teMaximCincDigits(valor2)) {
            mostrarError(getString(R.string.error_maxim_cinc_digits));
            return;
        }

        int operacioId = obtenirOperacioSeleccionada();
        if (operacioId == -1) {
            mostrarError(getString(R.string.error_sense_operacio));
            return;
        }

        BigInteger n1 = new BigInteger(valor1);
        BigInteger n2 = new BigInteger(valor2);
        BigInteger resultat;

        if (operacioId == R.id.rbSumar) {
            resultat = n1.add(n2);
        } else if (operacioId == R.id.rbRestar) {
            resultat = n1.subtract(n2);
        } else if (operacioId == R.id.rbMultiplicar) {
            resultat = n1.multiply(n2);
        } else if (operacioId == R.id.rbDividir) {
            if (BigInteger.ZERO.equals(n2)) {
                mostrarError(getString(R.string.error_divisio_zero));
                return;
            }
            resultat = n1.divide(n2);
        } else if (operacioId == R.id.rbElevar) {
            if (n2.signum() < 0 || n2.compareTo(BigInteger.valueOf(30)) > 0) {
                mostrarError(getString(R.string.error_exponent));
                return;
            }
            resultat = n1.pow(n2.intValue());
        } else if (operacioId == R.id.rbMod) {
            if (BigInteger.ZERO.equals(n2)) {
                mostrarError(getString(R.string.error_mod_zero));
                return;
            }
            resultat = n1.remainder(n2);
        } else if (operacioId == R.id.rbCombinatoria) {
            resultat = calcularCombinacions(n1, n2);
            if (resultat == null) {
                return;
            }
        } else {
            mostrarError(getString(R.string.error_sense_operacio));
            return;
        }

        mostrarResultat(resultat);
    }

    // Metode per netejar tot: EditText, resultat, errors i seleccio dels RadioGroup.
    public void esborrarTot(View view) {
        et1.setText("");
        et2.setText("");
        canviIntern = true;
        rgOperacionsTop.clearCheck();
        rgOperacionsBottom.clearCheck();
        canviIntern = false;
        tv1.setText(getString(R.string.resultat_buit));
        tv2.setText("");
    }

    private void configurarSeleccioUnica() {
        rgOperacionsTop.setOnCheckedChangeListener((group, checkedId) -> {
            if (canviIntern || checkedId == -1) {
                return;
            }
            canviIntern = true;
            rgOperacionsBottom.clearCheck();
            canviIntern = false;
        });

        rgOperacionsBottom.setOnCheckedChangeListener((group, checkedId) -> {
            if (canviIntern || checkedId == -1) {
                return;
            }
            canviIntern = true;
            rgOperacionsTop.clearCheck();
            canviIntern = false;
        });
    }

    private int obtenirOperacioSeleccionada() {
        int operacioTop = rgOperacionsTop.getCheckedRadioButtonId();
        if (operacioTop != -1) {
            return operacioTop;
        }
        return rgOperacionsBottom.getCheckedRadioButtonId();
    }

    private boolean esEnterValid(String valor) {
        return valor.matches("-?\\d+");
    }

    private boolean teMaximCincDigits(String valor) {
        String digits = valor.startsWith("-") ? valor.substring(1) : valor;
        return digits.length() <= MAX_DIGITS;
    }

    private void mostrarError(String error) {
        tv1.setText(getString(R.string.resultat_buit));
        tv2.setText(error);
    }

    private void mostrarResultat(BigInteger resultat) {
        tv1.setText(String.valueOf(resultat));
        tv2.setText("");
    }

    private BigInteger calcularCombinacions(BigInteger n, BigInteger r) {
        if (n.signum() < 0 || r.signum() < 0) {
            mostrarError(getString(R.string.error_combinatoria_negatius));
            return null;
        }

        if (r.compareTo(n) > 0) {
            mostrarError(getString(R.string.error_combinatoria_ordre));
            return null;
        }

        if (n.compareTo(BigInteger.valueOf(30)) > 0 || r.compareTo(BigInteger.valueOf(30)) > 0) {
            mostrarError(getString(R.string.error_combinatoria_limit));
            return null;
        }

        BigInteger numerador = factorial(n.intValue());
        BigInteger denominador = factorial(r.intValue()).multiply(factorial(n.subtract(r).intValue()));
        return numerador.divide(denominador);
    }

    private BigInteger factorial(int valor) {
        BigInteger resultat = BigInteger.ONE;
        for (int i = 2; i <= valor; i++) {
            resultat = resultat.multiply(BigInteger.valueOf(i));
        }
        return resultat;
    }
}