package com.example.repaso_ad

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.repaso_ad.ui.theme.Repaso_ADTheme
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Repaso_ADTheme {
                Crud()
            }
        }
    }
}

@Composable
fun Crud(){
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        OutlinedTextField(
            value = nombre,
            onValueChange = {nombre = it},
            label = { Text("nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = descripcion,
            onValueChange = {descripcion = it},
            label = { Text("descripcion") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = precio,
            onValueChange = {precio = it},
            label = { Text("precio") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))

        Button({
            scope.launch {
                mensaje = insertar(nombre, descripcion, precio)
            }

        }) {Text("Insertar")}

        Button({
            scope.launch {
                mensaje = consultaNombre(nombre)
            }
        }) {Text("Consulta Por Código")}


        Button({
            scope.launch {
                mensaje = borrarNombre(nombre)
            }
            })
        { Text("Borrar por código")}

        Button({
            scope.launch {
                mensaje = modifica(nombre, descripcion, precio)
            }})
        { Text("Modificación")}

        Button({
            scope.launch {
                listar()
            }})
        {Text("Listar") }

        Text(text = "mensaje:")
        Text(text = mensaje)
    }
}
suspend fun insertar(nom: String, desc: String, prec: String): String{
    return  try {
        val db = FirebaseFirestore.getInstance()
        val ins = hashMapOf(
            "Nombre" to nom,
            "Descripcion" to desc,
            "Precio" to prec
        )
        db.collection("Productos").add(ins).await()
        "Producto insertado:\nNombre: $nom"
    }catch (e: Exception){
        "Error al insertar: ${e.message}"
    }

}

suspend fun consultaNombre(nom: String): String{

val db = FirebaseFirestore.getInstance()
    if(nom.isBlank()){ //si campo de nombre esta vacio
        return "No se ha encomtrado documento con nombre $nom"
    }
    return try {
        val document = db.collection("Productos") // accede a la table Productos en Firestore
            .whereEqualTo("Nombre",nom)// filtra documentos donde el campo nom(Nombre) sea igual al parámetro
            .get() // ejecuta la consulta para obtener los documentos
            .await()
        if (document.isEmpty){ //si no hay documentos en el resultado
            "No se ha encomtrado documento con nombre $nom"
        }else{
            val product = document.documents[0] // obtiene el primer documento del resultado (índice 0)
            val descripcion = product.getString("Descripcion")?: "" // obtiene el campo Descripcion o null
            val precio = product.getString("Precio")?: ""
            "Consulta por nombre: $nom\n"+
                    "Producto encontrado\n"+
                    "Descripcion: $descripcion\n"+
                    "Precio: $precio"
        }
    }catch (e: Exception){
        "Error al consultar: ${e.message}"
        }

}
suspend fun borrarNombre(nom: String): String{
    val db = FirebaseFirestore.getInstance()
    if(nom.isBlank()){
        return  "Ingrese un nombre para eliminar producto"
    }
    return try {
        val document = db.collection("Productos")
            .whereEqualTo("Nombre", nom)
            .get()
            .await()
        if(document.isEmpty){
            "No se ha encomtrado documento con nombre $nom"
        }else{
            document.documents[0].reference.delete()// obtiene la referencia del primer documento y lo elimina
            "Producto eleminado con exito"
        }
    }catch (e: Exception){
        " "
        }
}
suspend fun modifica(nom: String, desc: String, prec: String): String{
    val db = FirebaseFirestore.getInstance()
    if(nom.isBlank()){
        return  "Ingrese un código"
    }
    return try {
        val document = db.collection("Productos")
            .whereEqualTo("Nombre",nom)
            .get()
            .await()
        if(document.isEmpty){
            "No se ha encomtrado documento con nombre $nom"
        }else{
            // creas nueva mapa con datos modiifcados
            val modificar = hashMapOf<String, Any>(
                "Descripcion" to desc,
                "Precio" to prec
            )
            //modificas los datos de bd con los datos de mapa modificar
            document.documents[0].reference.update(modificar)
            "Producto: $nom se ha modificado con exito"
        }
    }catch (e: Exception){
        "Se ha producido un error ${e.message}"
    }

}


suspend fun listar(): String{
    return try {
        val db = FirebaseFirestore.getInstance()
        val document = db.collection("Productos")
            .get()
            .await()
                if(document.isEmpty){
                    "Base de datos no niene ningun producto"
                }else{
                    val lista = StringBuilder("Lista de productos:\n\n")// Usa StringBuilder para construir la lista
                    for(documents in document){
                        lista.append("Nombre: ${documents.getString("Nombre")?: ""}\n")
                        lista.append("Descripcion ${documents.getString("Descripcion")?:""}\n")
                        lista.append("Precio ${documents.getString("Precio")?:""}\n")
                    }
                    lista.toString()
                }
            }catch (e: Exception){
        "Se ha producido un error ${e.message}"
    }
    }


