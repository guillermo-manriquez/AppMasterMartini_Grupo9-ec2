package com.example.appmastermartini_grupo9.ui.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.model.Certificado
import com.example.appmastermartini_grupo9.model.FormatoCertificado
import java.io.File

/**
 * Exportación del certificado (M14): dibuja un PDF A4 horizontal con la marca Master Martini
 * usando android.graphics.pdf.PdfDocument y lo comparte con Intent.ACTION_SEND
 * a través del FileProvider de la app (cache-path "." en res/xml/file_paths.xml).
 */
object CertificadoPdf {

    // A4 horizontal en puntos (1/72 de pulgada)
    private const val ANCHO = 842
    private const val ALTO = 595

    // Colores de marca (mismos valores que ui/theme/Color.kt, como ARGB para android.graphics)
    private const val VERDE = 0xFF004D42.toInt()
    private const val VERDE_OSCURO = 0xFF001311.toInt()
    private const val DORADO = 0xFFB69F58.toInt()
    private const val CREMA = 0xFFF8F8F2.toInt()
    private const val GRIS = 0xFF304148.toInt()

    /** Genera el PDF en la caché de la app (carpeta certificados/) y devuelve el archivo. */
    fun generar(context: Context, certificado: Certificado): File {
        val documento = PdfDocument()
        try {
            val pagina = documento.startPage(PdfDocument.PageInfo.Builder(ANCHO, ALTO, 1).create())
            dibujar(context, pagina.canvas, certificado)
            documento.finishPage(pagina)

            val carpeta = File(context.cacheDir, "certificados").apply { mkdirs() }
            val archivo = File(carpeta, FormatoCertificado.nombreArchivo(certificado.codigo))
            archivo.outputStream().use { documento.writeTo(it) }
            return archivo
        } finally {
            documento.close()
        }
    }

    /** Genera el PDF y abre el selector de Android para compartirlo (correo, WhatsApp, Drive...). */
    fun compartir(context: Context, certificado: Certificado) {
        val archivo = generar(context, certificado)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Certificado Master Martini Academy: ${certificado.cursoTitulo}")
            putExtra(
                Intent.EXTRA_TEXT,
                "Terminé el curso \"${certificado.cursoTitulo}\" en Master Martini Academy. " +
                    "Código de verificación: ${certificado.codigo}"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, "Compartir certificado").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun dibujar(context: Context, canvas: Canvas, c: Certificado) {
        val centro = ANCHO / 2f

        // Fondo crema y doble marco (verde y dorado)
        canvas.drawColor(CREMA)
        val marco = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        marco.color = VERDE; marco.strokeWidth = 10f
        canvas.drawRect(RectF(18f, 18f, ANCHO - 18f, ALTO - 18f), marco)
        marco.color = DORADO; marco.strokeWidth = 2f
        canvas.drawRect(RectF(32f, 32f, ANCHO - 32f, ALTO - 32f), marco)

        // Logo de la marca (vector drawable); si no se puede dibujar, se sigue sin él
        runCatching {
            ContextCompat.getDrawable(context, R.drawable.logo)?.let { logo ->
                val lado = 64
                logo.setBounds((centro - lado / 2).toInt(), 50, (centro + lado / 2).toInt(), 50 + lado)
                logo.draw(canvas)
            }
        }

        fun texto(tamano: Float, color: Int, negrita: Boolean = false, cursiva: Boolean = false) =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = tamano
                this.color = color
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(
                    Typeface.SERIF,
                    when {
                        negrita && cursiva -> Typeface.BOLD_ITALIC
                        negrita -> Typeface.BOLD
                        cursiva -> Typeface.ITALIC
                        else -> Typeface.NORMAL
                    }
                )
            }

        canvas.drawText("MASTER MARTINI ACADEMY", centro, 140f, texto(14f, DORADO, negrita = true).apply { letterSpacing = 0.3f })
        canvas.drawText("Certificado de Aprobación", centro, 185f, texto(34f, VERDE_OSCURO, negrita = true))
        canvas.drawText("Se certifica que", centro, 228f, texto(14f, GRIS, cursiva = true))
        canvas.drawText(ajustar(c.usuarioNombre, 40), centro, 272f, texto(30f, VERDE, negrita = true))

        // Línea dorada bajo el nombre
        val linea = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DORADO; strokeWidth = 1.5f }
        canvas.drawLine(centro - 190f, 286f, centro + 190f, 286f, linea)

        canvas.drawText("aprobó satisfactoriamente el curso", centro, 318f, texto(14f, GRIS, cursiva = true))
        canvas.drawText(ajustar(c.cursoTitulo, 60), centro, 352f, texto(20f, VERDE_OSCURO, negrita = true))
        canvas.drawText(
            "impartido por ${c.chef}, con una duración de ${c.horasTexto}.",
            centro, 382f, texto(13f, GRIS)
        )

        // Pie: fecha (izquierda), sello (centro), código (derecha)
        val pieY = 480f
        canvas.drawLine(110f, pieY, 290f, pieY, linea)
        canvas.drawText(c.fechaLegible, 200f, pieY - 8f, texto(13f, VERDE_OSCURO, negrita = true))
        canvas.drawText("Fecha de emisión", 200f, pieY + 16f, texto(11f, GRIS))

        val sello = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DORADO }
        canvas.drawCircle(centro, pieY - 10f, 34f, sello)
        sello.color = CREMA; sello.style = Paint.Style.STROKE; sello.strokeWidth = 1.5f
        canvas.drawCircle(centro, pieY - 10f, 28f, sello)
        canvas.drawText("MM", centro, pieY - 3f, texto(20f, CREMA, negrita = true))

        canvas.drawLine(ANCHO - 290f, pieY, ANCHO - 110f, pieY, linea)
        canvas.drawText(c.codigo, ANCHO - 200f, pieY - 8f, texto(13f, VERDE_OSCURO, negrita = true))
        canvas.drawText("Código de verificación", ANCHO - 200f, pieY + 16f, texto(11f, GRIS))

        canvas.drawText(
            "Verifica este certificado en ms-cursos: GET /api/certificados/${c.codigo}",
            centro, ALTO - 48f, texto(9f, GRIS)
        )
    }

    // Recorta textos muy largos para que no se salgan de la página
    private fun ajustar(texto: String, maximo: Int): String =
        if (texto.length <= maximo) texto else texto.take(maximo - 1).trimEnd() + "…"
}
