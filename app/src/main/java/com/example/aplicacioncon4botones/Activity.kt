package com.example.aplicacioncon4botones

import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.provider.AlarmClock
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplicacioncon4botones.databinding.ActivityMainBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.example.aplicacioncon4botones.configuraciones.ConfigForCall
import com.example.aplicacioncon4botones.configuraciones.ConfigForPing
import com.example.aplicacioncon4botones.configuraciones.ConfigForURL
import com.example.aplicacioncon4botones.configuraciones.ConfigOptions

/**
 * Esta seccion de la aplicacion es utilizado para la llamada de metodos
 * que la interfaz necesita, constando de 4 simples botones los cuales tienen distintas funcionalidades
 * 1. Botón llamada tiene la funcion de llamar a un numero el cual nosotros le asignaremos en un menú que saldrá al persionarlo
 * 2. Botón de seteo de alarma a dos minutos
 * 3. Botón url, al presionarlo, saldra una tarjeta que capturará lo que le escribas, convirtiendolo en una url si no tiene su estructura o autocompletandolo para que no genere error
 * 4. Botón ubicacion, Parecido al anterior, es como el buscador de la ubicacion del google maps, el cual con poner cualquier cosa, te llevará a dicha cosa
 * 5. Boton que te lleva a un juego de adivinar dados
 * 6. Boton que te lleva a una pantalla para contar chistes
 * @author Daniel
 * @Version 1.1
 */

class Activity : AppCompatActivity() {
    private lateinit var configBinding : ActivityMainBinding

    //Variable usada para almacemar un tipo de biblioteca que me permite obtener las unidades horarias del sistema android
    @RequiresApi(Build.VERSION_CODES.N)

    private var unidades = Calendar.getInstance()

    private var classForFrameURL : ConfigForURL = ConfigForURL(this)

    private var classForFramePin : ConfigForPing = ConfigForPing(this)

    private lateinit var adapter : ArrayAdapter<String>

    private lateinit var sharedFich : SharedPreferences


    @SuppressLint("ResourceAsColor")
    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(configBinding.root)

        //enableEdgeToEdge()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //Glide, es una bliblioteca importada de github el cual tiene la funcion de hacer funcionar los gifs en imageView
        sharedFich = getSharedPreferences(getString(R.string.fichero_compalta),MODE_PRIVATE)

        //Esta zona comprueba si: si esta selccionado el checkBox, se activan los tres gifs que actuan como fondo, caso contrario, lo setea a un background negro
        var valor = sharedFich.getString(getString(R.string.Fondo), "S")
        if(valor != "N") {
            Glide.with(this).asGif().load(R.drawable.backgjev).into(configBinding.imagVF1)
            Glide.with(this).asGif().load(R.drawable.backgjev).into(configBinding.imagVF2)
            Glide.with(this).asGif().load(R.drawable.backgjev).into(configBinding.imagVF3)
        }else{
            configBinding.imagVF1.setBackgroundColor(R.color.negro)
            configBinding.imagVF2.setBackgroundColor(R.color.negro)
            configBinding.imagVF3.setBackgroundColor(R.color.negro)
        }
        Glide.with(this).asGif().load(R.drawable.jevil).into(configBinding.jevilsView)
        configBinding.jevilsViewHurt.visibility = View.GONE

        start()
    }

    /**
     * En el metodo onStart, se asignan las funciones a todos los botones mas no la logica
     */
    @RequiresApi(Build.VERSION_CODES.N)
     fun start() {
         //Aqui se comprueban los parametros del slicer o switch, si eres amable, tendras permitido hablar con jevil mediante el muestreo de datos
         //...si as introducido datos, en caso contrario, no te reconiocerá y te lo estará recordando constantemente si lo tocas
        var valor = sharedFich.getString(getString(R.string.amable), "N")
        if(valor != "S"){
        configBinding.jevilsView.setOnClickListener {
            configBinding.jevilsView.visibility =  View.GONE
            configBinding.jevilsViewHurt.visibility = View.VISIBLE
            Thread{
                Thread.sleep(1000)
                runOnUiThread {
                    configBinding.jevilsView.visibility = View.VISIBLE
                    configBinding.jevilsViewHurt.visibility = View.GONE

                }
            }.start()
        }
        }else {
            //Aqui se obtienen los resultados de los huecos, en caso de estar vacios o de no haber introducido datos por primera vez, seguirá el flujo contrario
            var nombre = sharedFich.getString(getString(R.string.nombreDeUsuario), "Error")
            var fecha = sharedFich.getString(getString(R.string.Fecha), "Error")
            var pais = sharedFich.getString(getString(R.string.Pais), "Error")

            if (nombre != "Error" || fecha != "Error" || pais != "Error") {
                configBinding.jevilsView.setOnClickListener {
                    AlertDialog.Builder(this).setTitle("Jevil")
                        .setMessage("HEY!! Asique tu nombre es $nombre")
                        .setPositiveButton("Aceptar") { dialog, _ ->

                            AlertDialog.Builder(this).setTitle("Jevil")
                                .setMessage("Encantado, soy jevil, tomaré un registro de esta fecha $fecha en mi memoria JUJUJU")
                                .setPositiveButton("Aceptar") { dialog, _ ->

                                    AlertDialog.Builder(this).setTitle("Jevil")
                                        .setMessage("Ademas vives en $pais... No tengo nada mas que decir, ya puedes irte")
                                        .setPositiveButton("Aceptar") { dialog, _ ->
                                            dialog.dismiss()
                                        }.show()

                                }.show()

                        }.show()
                }
            } else {
                configBinding.jevilsView.setOnClickListener {
                    AlertDialog.Builder(this).setTitle("Jevil")
                        .setMessage("MMMmm... Quien eres y que quieres, no te conozco, no me toques")
                        .setPositiveButton("Aceptar") { dialog, _ ->
                            dialog.dismiss()
                        }.show()
                }
            }
          }





        configBinding.callButton.setOnClickListener {
            val intencion = Intent(this, ConfigForCall::class.java)
                intencion.apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
            startActivity(intencion)
        }


        configBinding.URLbutton.setOnClickListener {
            classForFrameURL.tarjetaIntroductoria()
        }

        configBinding.alarmButton.setOnClickListener {
            try {
                //LLamo a una clase llamada "calendar" perteneciente de java, que permite obtener una unidad especifica del sistema android
                var mins = unidades.get(java.util.Calendar.MINUTE)
                var hors = unidades.get(java.util.Calendar.HOUR_OF_DAY)
                mins += 2
                if(mins >= 60 ){
                    mins = 1
                    hors += 1
                    if(hors >= 24){
                        hors = 0
                    }
                }

                val intencion =
                    //El comando necesitado para que intent pueda acceder al reloj del sistema y setear una alarma es AlarmClock....
                    //Y pasandole con el put extra una serie de valores, podemos setear una alarma a la cantidad de tiempo que deseemos
                    //Aunque mi objetivo sea setear una alarma para dos minutos despues, es recomendable almacenar y llamar a todos los valores anteriores al que cambia
                    //Puesto que hay ciertas diferencias en los relojes de los distintos androids y algunos pueden no considerar que el valor "minutos" sea para los minutos y ponerlos en horas
                    //ademas de que algunos sistemas (Principalmente por el idioma) requieren de la seleccion de un formato AM o PM y eso se arregla con: java.util.Calendar.HOUR_OF_DAY
                    Intent(AlarmClock.ACTION_SET_ALARM).apply {
                        putExtra(AlarmClock.EXTRA_HOUR, hors)
                        putExtra(AlarmClock.EXTRA_MINUTES, mins)
                        //Este sirve para saltar el paso extra de darle al boton aceptar
                        putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                    }

                startActivity(intencion)
            }catch (e: Exception){
                toastMaker(e.message)
            }
        }

        configBinding.ubicationButton.setOnClickListener {
            classForFramePin.tarjetaDeUbi()
        }

        configBinding.gamblinButton.setOnClickListener {
            val intencion = Intent(this, AdivinaScreenAct::class.java)
            intencion.apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intencion)
        }
        configBinding.chisteButton.setOnClickListener {
            val intencion = Intent(this, ActividadChistes::class.java)
            intencion.apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intencion)
        }

        configBinding.configButton.setOnClickListener {
            val intencion = Intent(this, ConfigOptions::class.java)
            intencion.apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP and Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intencion)
        }

    }
    //Metodo que me ayuda a ahorrar la creacion de tantos toasts
    fun toastMaker(message : String?){
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}