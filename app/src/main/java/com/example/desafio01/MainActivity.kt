package com.example.desafio01

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var etMontoTotal: EditText
    private lateinit var etNumeroPersonas: EditText
    private lateinit var rgOpcionesPropina: RadioGroup
    private lateinit var rbOtra: RadioButton
    private lateinit var etPropinaPersonalizada: EditText
    private lateinit var cbIncluirIVA: CheckBox
    private lateinit var btnCalcular: Button
    private lateinit var btnLimpiar: Button
    private lateinit var tvResultado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        etMontoTotal = findViewById(R.id.etMontoTotal)
        etNumeroPersonas = findViewById(R.id.etNumeroPersonas)
        rgOpcionesPropina = findViewById(R.id.rgOpcionesPropina)
        rbOtra = findViewById(R.id.rbOtra)
        etPropinaPersonalizada = findViewById(R.id.etPropinaPersonalizada)
        cbIncluirIVA = findViewById(R.id.cbIncluirIVA)
        btnCalcular = findViewById(R.id.btnCalcular)
        btnLimpiar = findViewById(R.id.btnLimpiar)
        tvResultado = findViewById(R.id.tvResultado)


        rgOpcionesPropina.setOnCheckedChangeListener { _, idSeleccionado ->
            etPropinaPersonalizada.visibility = if (idSeleccionado == R.id.rbOtra) View.VISIBLE else View.GONE  //mostrar/esconder
        }



        btnCalcular.setOnClickListener {
            if (validarCampos()) {
                calcularPropina()
            }
        }


        btnLimpiar.setOnClickListener {
            limpiarCampos()
        }
    }

    private fun validarCampos(): Boolean {

        if (etMontoTotal.text.isBlank()) {
            etMontoTotal.error = "Ingrese el monto total"
            return false
        }


        if (etNumeroPersonas.text.isBlank()) {
            etNumeroPersonas.error = "Ingrese el número de personas"
            return false
        }


//        if (rbOtra.isChecked && etPropinaPersonalizada.text.isBlank()) {
//            etPropinaPersonalizada.error = "Ingrese un porcentaje"                 //personalizado
//            return false
//        }

        return true
    }

    private fun calcularPropina() {
        try {

            val montoTotal = etMontoTotal.text.toString().toDouble()
            if (montoTotal <= 0) {
                etMontoTotal.error = "ese monto tiene que ser mayor a 0 tu"
                return
            }


            val numeroPersonas = etNumeroPersonas.text.toString().toInt()
            if (numeroPersonas <= 0) {
                etNumeroPersonas.error = "Debe haber al menos 1 persona"
                return
            }
            if (numeroPersonas > 20) {
                etNumeroPersonas.error = "Máximo 20 personas"
                return
            }


            val porcentajePropina = when (rgOpcionesPropina.checkedRadioButtonId) {
                R.id.rb10Porciento -> 10.0
                R.id.rb15Porciento -> 15.0
                R.id.rb20Porciento -> 20.0
                R.id.rbOtra -> {

                    val propina = etPropinaPersonalizada.text.toString().toDouble()
                    if (propina < 0) {
                        etPropinaPersonalizada.error = "No puede ser negativo para la propina"
                        return
                    }
                    if (propina > 100) {
                        etPropinaPersonalizada.error = "eso es mucho, maximo 100"
                        return
                    }
                    propina
                }
                else -> 0.0
            }


            val totalConIVA = if (cbIncluirIVA.isChecked) {
                montoTotal * 1.16
            } else {
                montoTotal
            }


            val montoPropina = totalConIVA * (porcentajePropina / 100)
            val totalPorPersona = (totalConIVA + montoPropina) / numeroPersonas  //personas


            val df = DecimalFormat("#.##")
            val textoResultado = """
                Total con ${if (cbIncluirIVA.isChecked) "IVA" else "sin IVA"}: $${df.format(totalConIVA)}
                Propina ($porcentajePropina%): $${df.format(montoPropina)}
                Total por persona: $${df.format(totalPorPersona)}
            """.trimIndent()


            tvResultado.text = textoResultado
            tvResultado.visibility = View.VISIBLE

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Ingrese valores numéricos válidos", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun limpiarCampos() {

        etMontoTotal.text.clear()
        etNumeroPersonas.text.clear()
        rgOpcionesPropina.clearCheck()
        etPropinaPersonalizada.text.clear()
        etPropinaPersonalizada.visibility = View.GONE
        cbIncluirIVA.isChecked = false
        tvResultado.visibility = View.GONE



        etMontoTotal.error = null
        etNumeroPersonas.error = null
        etPropinaPersonalizada.error = null
    }
}