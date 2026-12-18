package com.hideseek.game

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class GameRenderer : GLSurfaceView.Renderer {

    val player = PlayerController()

    @Volatile
    var cameraAngle = 0f

    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private val finalMatrix = FloatArray(16)

    private var program = 0
    private var positionHandle = 0
    private var matrixHandle = 0
    private var colorHandle = 0

    private lateinit var vertices: FloatBuffer

    private val vertexShader = """
        uniform mat4 uMVP;
        attribute vec4 aPosition;
        void main() {
            gl_Position = uMVP * aPosition;
        }
    """

    private val fragmentShader = """
        precision mediump float;
        uniform vec4 uColor;
        void main() {
            gl_FragColor = uColor;
        }
    """

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.45f, 0.75f, 0.95f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        program = createProgram(vertexShader, fragmentShader)

        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        matrixHandle = GLES20.glGetUniformLocation(program, "uMVP")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")

        val data = floatArrayOf(
            -0.5f,-0.5f,0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f,
            -0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,0.5f,0.5f,

            0.5f,-0.5f,-0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f,
            0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,0.5f,-0.5f,

            -0.5f,-0.5f,-0.5f, -0.5f,-0.5f,0.5f, -0.5f,0.5f,0.5f,
            -0.5f,-0.5f,-0.5f, -0.5f,0.5f,0.5f, -0.5f,0.5f,-0.5f,

            0.5f,-0.5f,0.5f, 0.5f,-0.5f,-0.5f, 0.5f,0.5f,-0.5f,
            0.5f,-0.5f,0.5f, 0.5f,0.5f,-0.5f, 0.5f,0.5f,0.5f,

            -0.5f,0.5f,0.5f, 0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f,
            -0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,-0.5f,

            -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f,
            -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,0.5f
        )

        vertices = ByteBuffer.allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()

        vertices.put(data)
        vertices.position(0)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)

        val ratio = width.toFloat() / height.coerceAtLeast(1)

        Matrix.frustumM(
            projection, 0,
            -ratio, ratio, -1f, 1f, 1f, 100f
        )
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(
            GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT
        )

        GLES20.glUseProgram(program)

        val px = player.x
        val pz = player.z

        val distance = 12f
        val angle = cameraAngle

        val cameraX = px + sin(angle) * distance
        val cameraZ = pz + cos(angle) * distance

        Matrix.setLookAtM(
            view, 0,
            cameraX, 7f, cameraZ,
            px, 0f, pz,
            0f, 1f, 0f
        )

        drawCube(0f, -1f, 0f, 15f, 0.5f, 15f,
            0.18f, 0.55f, 0.22f)

        drawTree(-4f, -3f)
        drawTree(4f, -3f)
        drawTree(-5f, 3f)
        drawTree(5f, 3f)
        drawTree(0f, -5f)

        drawCube(-2f, -0.2f, 1f, 1.5f, 1.5f, 1.5f,
            0.45f, 0.25f, 0.12f)

        drawCube(2f, -0.2f, -2f, 1.5f, 1.5f, 1.5f,
            0.5f, 0.3f, 0.15f)

        drawCube(px, 0f, pz, 0.6f, 1.5f, 0.6f,
            0.1f, 0.2f, 0.9f)
    }

    private fun drawTree(x: Float, z: Float) {
        drawCube(x, 0f, z, 0.5f, 3f, 0.5f,
            0.35f, 0.18f, 0.08f)

        drawCube(x, 2f, z, 2.5f, 2.5f, 2.5f,
            0.08f, 0.4f, 0.12f)
    }

    private fun drawCube(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float
    ) {
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, sx, sy, sz)

        Matrix.multiplyMM(mvp, 0, view, 0, model, 0)
        Matrix.multiplyMM(finalMatrix, 0, projection, 0, mvp, 0)

        GLES20.glUniformMatrix4fv(
            matrixHandle, 1, false, finalMatrix, 0
        )

        GLES20.glUniform4f(colorHandle, r, g, b, 1f)

        vertices.position(0)
        GLES20.glEnableVertexAttribArray(positionHandle)

        GLES20.glVertexAttribPointer(
            positionHandle, 3,
            GLES20.GL_FLOAT, false, 12, vertices
        )

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36)
        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    private fun createProgram(vertex: String, fragment: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertex)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragment)

        return GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        return shader
    }
}
