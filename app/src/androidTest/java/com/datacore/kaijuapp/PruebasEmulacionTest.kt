package com.datacore.kaijuapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de emulación (Instrumentadas / Compose UI Tests).
 * Comprueban el funcionamiento de la aplicación en pantalla ejecutándose en un emulador Android.
 */
@RunWith(AndroidJUnit4::class)
class PruebasEmulacionTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    /**
     * Prueba 1: Verifica que en la pantalla de Login al presionar "Iniciar sesión"
     * sin llenar los campos se muestre el mensaje de error correspondiente.
     */
    @Test
    fun prueba01_pantallaLoginValidacionFormularioVacio() {
        // Verificar que los elementos iniciales de login estén presentes
        composeTestRule.onNodeWithText("Usuario").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeTestRule.onNodeWithText("Iniciar sesión").assertIsDisplayed()

        // Hacer clic en "Iniciar sesión" con campos vacíos
        composeTestRule.onNodeWithText("Iniciar sesión").performClick()

        // Verificar mensaje de error de validación en pantalla
        composeTestRule.onNodeWithText("Ingresa tu usuario").assertIsDisplayed()
    }

    /**
     * Prueba 2: Comprueba un inicio de sesión exitoso ingresando credenciales válidas
     * y verificando la navegación a la pantalla de Menú principal.
     */
    @Test
    fun prueba02_loginExitosoYNavegacionAMenuPrincipal() {
        // Ingresar usuario "Admin"
        composeTestRule.onNodeWithText("Usuario").performTextInput("Admin")

        // Ingresar contraseña "admin1"
        composeTestRule.onNodeWithText("Contraseña").performTextInput("admin1")

        // Hacer clic en "Iniciar sesión"
        composeTestRule.onNodeWithText("Iniciar sesión").performClick()

        // Verificar que navegó al menú principal y se muestra la bienvenida con el nombre del usuario
        composeTestRule.onNodeWithText("Hola, Admin").assertIsDisplayed()
        composeTestRule.onNodeWithText("Catálogo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Movimientos").assertIsDisplayed()
    }
}
