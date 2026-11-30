package com.example.aplicacioncon4botones.configuraciones

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacioncon4botones.R
import com.example.aplicacioncon4botones.databinding.ConfMenuBinding
import androidx.core.content.edit

/**
 * Clase dedicada a la configuracion de algunas de las opciones para poder interactuar con la mascota
 * En esta clase se podra configurar el nombre, la fecha y el pais principalmente
 * Luego una serie de acciones que cambian el comportamiento de jevil y el fondo
 */
class ConfigOptions : AppCompatActivity() {
    private lateinit var confgB : ConfMenuBinding

    private lateinit var shareFich : SharedPreferences

    private lateinit var listaAl : MutableList<String>

    private lateinit var adapter : ArrayAdapter<String>

    private var dia = 0;
    private var mes = 0;
    private var año = 0;

    private var pais = "Selecciona uno"



    object paises {
        var namePaises = arrayOf("Selecciona uno",
            "España", "Francia eu...", "Alemania", "Italia", "Portugal", "Reino Unido",
            "Irlanda", "Países Bajos", "Bélgica", "Suiza", "Austria", "Polonia", "Grecia",
            "Noruega", "Suecia", "Finlandia", "Dinamarca", "Estados Unidos", "Canadá", "México",
            "Brasil", "Argentina", "Chile", "Colombia", "Perú", "Japón", "China", "Corea del Sur", "India",
            "Australia", "Nueva Zelanda", "Egipto", "Marruecos", "Sudáfrica", "Nigeria",
            "Arabia Saudí", "Turquía", "Rusia", "Ucrania", "Indonesia");
    }

    /**
     * Clase onCreate, sin mucho misterio
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        confgB = ConfMenuBinding.inflate(layoutInflater)
        setContentView(confgB.root)

        ViewCompat.setOnApplyWindowInsetsListener(confgB.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


    }

    /**
     * Clase OnStart, esta se encarga de cambiar la lista de paises auno mutable,
     * Iniciar el adaptador para que aparezcan en el espiner
     * Comprobar que los valores del switch y del checkbox tengan una serie de valores para determinar si estar activos o no
     * Luego, Una vez dentro tendras la posibilidad de introducir datos para jevil, este se quedará con los ultimos datos
     * validos introducidos en el programa, por lo que no se resetearán si salen del menu con los datos vacios
     * (Conformado por un textfield, un spinner<String> y un dataPicker como datos esenciales, que se recogerán cuando le des al boton de volver)
     * Si dejas alguno de los campos vacios, no se recogerá ninguno, ademas de que se te pedirá confirmacion de la salida en ese caso, puesto que
     * puedes entrar a dicho menú solo con la intencion de activar o desactivar el checkbox o el switch para cambiar o el background o tu forma de tratar a jevil
     *
     */
    override fun onStart() {
        super.onStart()
        listaAl = paises.namePaises.toMutableList()


        adapterInit()

        shareFich = getSharedPreferences(getString(R.string.fichero_compalta),MODE_PRIVATE)
        var valor = shareFich.getString(getString(R.string.Fondo), "S")
        if(valor == "S"){
            confgB.fondoSetter.isChecked = true
        }
        if(valor == "N"){
            confgB.fondoSetter.isChecked = false
        }

        var slic = shareFich.getString(getString(R.string.amable), "N")

        if(slic == "S"){
            confgB.pegarSwitch.isChecked = true
        }
        if(slic == "N"){
            confgB.pegarSwitch.isChecked = false
        }

        confgB.volverDelConf.setOnClickListener {
            obtDate()
            var textoI = confgB.nombreField.text?.toString()

            if((textoI != "") && (pais != "Selecciona uno") && (dia != 0 || mes != 0 || año != 0)){
                Toast.makeText(this@ConfigOptions, "Bien", Toast.LENGTH_LONG).show()
                shareFich = getSharedPreferences(getString(R.string.fichero_compalta),MODE_PRIVATE)

                shareFich.edit { putString(getString(R.string.nombreDeUsuario), textoI) }
                shareFich.edit { putString(getString(R.string.Fecha), "$dia-$mes-$año") }
                shareFich.edit { putString(getString(R.string.Pais), pais) }

                val intencion = Intent(this, com.example.aplicacioncon4botones.Activity::class.java)
                intencion.apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(intencion)
            }else {
                AlertDialog.Builder(this).setTitle("¿Estas seguro?")
                    .setMessage("¿Estas seguro de que quieres continuar? Si no completas todo, posiblemente no le agrades a jevil")
                    .setPositiveButton("Si") { _, _ ->
                        val intencion =
                            Intent(this, com.example.aplicacioncon4botones.Activity::class.java)
                        intencion.apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(intencion)
                    }.setNegativeButton("NO") { dialog, _ -> dialog.dismiss() }.show()
            }
        }

        confgB.fondoSetter.setOnClickListener { fondoSetter() }

        confgB.pegarSwitch.setOnClickListener { amableSetter() }



        confgB.spinnerPaises.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long
                ) {
                    var texto = parent?.getItemAtPosition(position).toString();
                    if(texto == "Selecciona uno"){
                        pais = "Selecciona uno"
                    }else {
                        pais = parent?.getItemAtPosition(position).toString()
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    Toast.makeText(this@ConfigOptions, "No has seleccionado nada", Toast.LENGTH_LONG).show()
                }
            }

    }

    /**
     * Este adaptador adapata a un formato legible la lista de paises obtenida por el objeto y pasada a lista mutable al inicio del programa
     */
    fun adapterInit(){
        adapter = ArrayAdapter<String> (
            this,
            androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
            listaAl
        )
        confgB.spinnerPaises.setAdapter(adapter)
    }

    /**
     * Relacionado junto con el dataPicker, este metodo recoge su informacion de manera sencilla
     * y lo setea a unos valores establecidos al ser llamado
     */
    fun obtDate(){
        dia = confgB.editTextDate.dayOfMonth;
        mes = confgB.editTextDate.month;
        año = confgB.editTextDate.year;
    }

    /**
     * FondoSetter y amableSetter, tienen la intencion de cambiar una unica caracteristica, pero en funcionalidad son iguales
     *
     * FondoSetter: Cambia un valor necesario del documento compartido para que en el activity principal se sepa si hay que
     * poner o no poner el fondo animado
     *
     * amableSetter: Tiene la finalidad de decirle al main si quieres pegar o no a Jevil, sisi, pegar, golpear
     */
    fun fondoSetter(){
        shareFich = getSharedPreferences(getString(R.string.fichero_compalta),MODE_PRIVATE)
        var valor = shareFich.getString(getString(R.string.Fondo), "S")

        if(valor == "S"){
            shareFich.edit { putString(getString(R.string.Fondo), "N") }
        }
        if(valor == "N"){
            shareFich.edit { putString(getString(R.string.Fondo), "S") }
        }
    }

    fun amableSetter(){
        shareFich = getSharedPreferences(getString(R.string.fichero_compalta),MODE_PRIVATE)
        var valor = shareFich.getString(getString(R.string.amable), "N")

        if(valor == "S"){
            shareFich.edit { putString(getString(R.string.amable), "N") }
        }
        if(valor == "N"){
            shareFich.edit { putString(getString(R.string.amable), "S") }
        }

    }


}