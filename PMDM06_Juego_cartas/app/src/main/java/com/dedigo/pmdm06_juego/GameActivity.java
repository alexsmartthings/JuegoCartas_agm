package com.dedigo.pmdm06_juego;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;

public class GameActivity extends Activity {

    Toast toast;
    ImageButton imb00, imb01, imb02, imb10, imb11, imb12, imb20, imb21, imb22, imb30, imb31, imb32;
    ImageButton[] tablero = new ImageButton[12];
    TextView txtRecord, txtIntentos, txtAciertos;
    int record, intentos, aciertos;
    int[] imagenes;
    int[] sonidos;
    int fondo;

    ArrayList<Integer> arrayDesordenado;
    ImageButton primero;
    int numeroPrimero, numeroSegundo;
    boolean bloqueo = false;
    final Handler temporizador = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        Bundle datos = getIntent().getExtras();
        if(datos != null){
            record = datos.getInt("record");
        }

        iniciar();
    }

    private void cargarTablero() {
        tablero[0] = imb00 = findViewById(R.id.imb00);
        tablero[1] = imb01 = findViewById(R.id.imb01);
        tablero[2] = imb02 = findViewById(R.id.imb02);
        tablero[3] = imb10 = findViewById(R.id.imb10);
        tablero[4] = imb11 = findViewById(R.id.imb11);
        tablero[5] = imb12 = findViewById(R.id.imb12);
        tablero[6] = imb20 = findViewById(R.id.imb20);
        tablero[7] = imb21 = findViewById(R.id.imb21);
        tablero[8] = imb22 = findViewById(R.id.imb22);
        tablero[9] = imb30 = findViewById(R.id.imb30);
        tablero[10] = imb31 = findViewById(R.id.imb31);
        tablero[11] = imb32 = findViewById(R.id.imb32);
    }

    private void cargarTextos() {
        intentos = 0;
        aciertos = 0;
        txtRecord = findViewById(R.id.txtRecordGame);
        txtIntentos = findViewById(R.id.txtIntentos);
        txtAciertos = findViewById(R.id.txtAciertos);
        txtRecord.setText("" + record);
        txtIntentos.setText("" + intentos);
        txtAciertos.setText("" + aciertos);
    }

    private void cargarImagenes() {
        imagenes = new int[]{
                R.drawable.caballo,
                R.drawable.gato,
                R.drawable.cerdo,
                R.drawable.pato,
                R.drawable.perro,
                R.drawable.vaca,
        };
        fondo = R.drawable.cara;
    }

    private void cargarSonidos() {
        sonidos = new int[]{
                R.raw.caballo,
                R.raw.gato,
                R.raw.cerdo,
                R.raw.pato,
                R.raw.perro,
                R.raw.vaca,
        };
    }

    private ArrayList<Integer> barajar(int longitud) {
        ArrayList<Integer> result = new ArrayList<>();
        for (int i = 0; i < longitud * 2; i++) {
            result.add(i % longitud);
        }
        Collections.shuffle(result);
        return result;
    }

    private void comprobarSeleccion(int i, final ImageButton imb) {
        // 1) Reproduce el sonido: MediaPlayer debe llamar a create (this, sonidos [arrayDesordenado.get(i))).start()
        if (sonidos != null && arrayDesordenado.get(i) < sonidos.length) {
            MediaPlayer.create(this, sonidos[arrayDesordenado.get(i)]).start();
        }

        //Animación de la imagen
        @SuppressLint("ResourceType") Animator animator =
                AnimatorInflater.loadAnimator(this, R.anim.rotar_y);

        // 2) Anima la imagen: animator debe llamar a setTarget y le pasamos imb como parámetro.
        // Después animator debe llamar a start().
        animator.setTarget(imb);
        animator.start();

        if (primero == null) {
            // 3) igualar imb a primero
            primero = imb;
            // 4) Para escalar la imagen y centrarla, primero debe llamar a setScaleType y se le pasa como parámetro ImageView.ScaleType.CENTER CROP
            primero.setScaleType(ImageView.ScaleType.CENTER_CROP);
            // 5) Mostramos las imágenes: primero llama a set ImageResource y le pasa como parámetro
            // la posición del array imagenes (arrayDesordenado.get(i)]
            primero.setImageResource(imagenes[arrayDesordenado.get(i)]);
            //6) Deshabilitamos el botón: primero llama a setEnabled y le pasa false.
            primero.setEnabled(false);
            //7) para guardar el número de la imagen, arrayDesordenado.get(i) debe ser igual a numeroPrimero.
            numeroPrimero = arrayDesordenado.get(i);
        } else {
            //8) Bloqueamos el panel igualando a bloqueo el valor true.
            bloqueo = true;
            //9) Igualamos imb a segundo y, seguidamente, segundo llama a setScaleType pasándole como parámetro ImageView.ScaleType.CENTER CROP.
            // Después, segundo debe llamar a set ImageResource y le pasa imagenes [arrayDesordenado.get(i)]
            ImageButton segundo = imb;
            segundo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            segundo.setImageResource(imagenes[arrayDesordenado.get(i)]);
            // 10) segundo llama a setEnabled y le pasa false para deshabilitar el botón y después debe cumplirse que numeroSegundo arrayDesordenado.get(i);
            segundo.setEnabled(false);
            numeroSegundo = arrayDesordenado.get(i);
            //11) Suma intentos haciendo intentos++ y actualiza el valor en la vista haciendo txtIntentos.setText("" + intentos)
            intentos++;
            txtIntentos.setText("" + intentos);

            if (numeroPrimero == numeroSegundo) { //Si hay coincidencia
                // 12) primero y segundo debe ser null y después bloqueo debe ser false.
                // Luego sumamos aciertos con aciertos++. Después, se actualiza el valor en la vista con txtAciertos.setText("" + aciertos)
                primero = null;
                bloqueo = false;
                aciertos++;
                txtAciertos.setText("" + aciertos);

                if (aciertos == imagenes.length) { //Si se han acertado todas
                    toast = Toast.makeText(getApplicationContext(), "Enhorabuena! \n Has ganado.", Toast.LENGTH_LONG);
                    toast.show(); //Muestra el mensaje
                    temporizador.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            //13) Creamos un nuevo intent haciendo Intent data = new Intent()
                            Intent data = new Intent();
                            //14) En el if si intentos es menor que record o record == 0
                            if (intentos < record || record == 0) { //Si hay nuevo record o es la primera partida
                                //15) Actualizar le valor del record haciendo que data llame a putExtra y le pasamos "record", intentos
                                data.putExtra("record", intentos);
                                //16) Llamamos a setResult y le pasamos RESULT OK y data
                                setResult(RESULT_OK, data);
                                toast = Toast.makeText(getApplicationContext(), "ii¡Nuevo record!!!", Toast.LENGTH_LONG);
                                //17) Mostramos el mensaje: toast llama a show
                                toast.show();
                            } else {
                                // 18) Mantén el valor del récord haciendo que data llame a putExtra("record", record)
                                data.putExtra("record", record);
                                //19) Devuelve los datos llamando a setResult (RESULT OK, data)
                                setResult(RESULT_OK, data);
                            }
                            finish(); //Sale
                        }
                    }, 2000); //Espera 2 segundos
                }
            } else { //Si no hay coincidencia
                temporizador.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        primero.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        primero.setImageResource(fondo); //Esconde la imagen
                        primero.setEnabled(true); // Habilita el botón

                        // 1) debes escribir las tres lineas anteriores pero quien llama a los métodos debe ser 'segundo'
                        // Nota: Aquí usamos 'imb' que es el botón que acabamos de pulsar (el segundo)
                        imb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        imb.setImageResource(fondo);
                        imb.setEnabled(true);

                        // 2) Borra la comprobación haciendo que primero sea null,
                        // después segundo sea null y por último bloqueo sea false para desbloquear el panel.
                        primero = null;
                        bloqueo = false;
                    }
                }, 500); //Espera 0,5 segundos
            }
        }
    }

    private void iniciar() {
        cargarTablero();
        cargarTextos();
        cargarImagenes();
        cargarSonidos();

        arrayDesordenado = barajar(imagenes.length);

        for (int i = 0; i < tablero.length; i++) {
            tablero[i].setScaleType(ImageView.ScaleType.CENTER_CROP);
            tablero[i].setImageResource(fondo);

            final int finalI = i;
            tablero[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (!bloqueo) {
                        comprobarSeleccion(finalI, tablero[finalI]);
                    }
                }
            });
            tablero[i].setEnabled(true);
        }
    }
}
