package com.mordy.q6music

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 10, 13)
    private val gold = Color.rgb(216, 181, 109)
    private var mediaPlayer: MediaPlayer? = null
    private var songs: List<Song> = emptyList()
    private var currentIndex = -1
    private var hiddenTapCount = 0
    private var lastTap = 0L
    private lateinit var root: LinearLayout
    private lateinit var status: TextView

    data class Song(val id: Long, val title: String, val artist: String, val uri: Uri)
    data class Trivia(val q: String, val choices: List<String>, val answer: Int)

    private val triviaBank = listOf(
        Trivia("Which planet is known as the Red Planet?", listOf("Venus", "Mars", "Jupiter", "Mercury"), 1),
        Trivia("How many sides does a hexagon have?", listOf("Five", "Six", "Seven", "Eight"), 1),
        Trivia("What is the largest ocean on Earth?", listOf("Atlantic", "Indian", "Pacific", "Arctic"), 2),
        Trivia("Which animal is the tallest?", listOf("Elephant", "Giraffe", "Camel", "Horse"), 1),
        Trivia("How many minutes are in two hours?", listOf("100", "110", "120", "80"), 2),
        Trivia("Which gas do plants absorb?", listOf("Oxygen", "Carbon dioxide", "Helium", "Hydrogen"), 1),
        Trivia("What is the capital of Italy?", listOf("Madrid", "Rome", "Athens", "Lisbon"), 1),
        Trivia("Which shape has three sides?", listOf("Square", "Triangle", "Pentagon", "Circle"), 1),
        Trivia("What is 9 × 7?", listOf("56", "63", "72", "69"), 1),
        Trivia("Which season comes after summer?", listOf("Spring", "Winter", "Autumn", "Summer"), 2),
        Trivia("Which instrument has black and white keys?", listOf("Violin", "Piano", "Trumpet", "Flute"), 1),
        Trivia("How many days are in a standard week?", listOf("Five", "Six", "Seven", "Eight"), 2)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        showTrivia()
    }

    private fun baseScreen() {
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 22, 24, 22)
            setBackgroundColor(bg)
        }
        setContentView(root)
    }

    private fun title(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 27f
        setTextColor(gold)
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        gravity = Gravity.CENTER
        setPadding(8, 14, 8, 18)
        setOnClickListener {
            val now = System.currentTimeMillis()
            hiddenTapCount = if (now - lastTap < 900) hiddenTapCount + 1 else 1
            lastTap = now
            if (hiddenTapCount >= 7) { hiddenTapCount = 0; showSecretCodeDialog() }
        }
    }

    private fun showTrivia() {
        baseScreen()
        root.addView(title("Q6  •  MUSIC ACCESS"))
        val intro = TextView(this).apply {
            text = "Answer all three questions to continue"
            textSize = 16f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }
        root.addView(intro)
        val chosen = triviaBank.shuffled().take(3)
        var index = 0
        var correct = 0
        val counter = TextView(this).apply { setTextColor(gold); textSize = 14f; gravity = Gravity.CENTER; setPadding(0, 22, 0, 10) }
        val question = TextView(this).apply { setTextColor(Color.WHITE); textSize = 20f; gravity = Gravity.CENTER; setPadding(4, 10, 4, 20) }
        val options = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        root.addView(counter)
        root.addView(question)
        root.addView(options)
        fun render() {
            counter.text = "QUESTION ${index + 1} OF 3"
            question.text = chosen[index].q
            options.removeAllViews()
            chosen[index].choices.forEachIndexed { i, choice ->
                val b = button(choice)
                b.setOnClickListener {
                    if (i == chosen[index].answer) {
                        correct++
                        index++
                        if (index == 3) showMusic() else render()
                    } else {
                        Toast.makeText(this, "Not quite — try again", Toast.LENGTH_SHORT).show()
                    }
                }
                options.addView(b)
            }
        }
        render()
    }

    private fun button(label: String): Button = Button(this).apply {
        text = label
        textSize = 15f
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply { cornerRadius = 18f; setColor(Color.rgb(31, 35, 42)); setStroke(1, gold) }
        val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 52)
        p.setMargins(0, 5, 0, 5)
        layoutParams = p
    }

    private fun showSecretCodeDialog() {
        val input = EditText(this).apply {
            hint = "Enter access code"
            inputType = 2
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
        }
        val box = LinearLayout(this).apply { setPadding(22, 8, 22, 0); addView(input) }
        AlertDialog.Builder(this).setTitle("Access").setView(box)
            .setPositiveButton("Enter") { _, _ ->
                when (input.text.toString()) {
                    "1325" -> openRegularMode()
                    "143858" -> showMusic()
                    else -> Toast.makeText(this, "Code not accepted", Toast.LENGTH_SHORT).show()
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun openRegularMode() {
        try {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val candidates = packageManager.queryIntentActivities(homeIntent, 0)
                .filter { it.activityInfo.packageName != packageName }
            val regularHome = candidates.firstOrNull()?.activityInfo
            if (regularHome != null) {
                homeIntent.setClassName(regularHome.packageName, regularHome.name)
                homeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(homeIntent)
            } else {
                Toast.makeText(this, "No other home screen is available. Change the default Home app in Android settings.", Toast.LENGTH_LONG).show()
            }
        } catch (_: Exception) {
            Toast.makeText(this, "Couldn't open the regular home screen", Toast.LENGTH_LONG).show()
        }
    }

    private fun showMusic() {
        baseScreen()
        root.addView(title("♫  MUSIC"))
        status = TextView(this).apply { text = "Choose a song"; setTextColor(Color.LTGRAY); textSize = 14f; gravity = Gravity.CENTER; setPadding(0, 4, 0, 12) }
        root.addView(status)
        val controls = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        val prev = button("|◀")
        val play = button("▶ / ❚❚")
        val next = button("▶|")
        listOf(prev, play, next).forEach { controls.addView(it, LinearLayout.LayoutParams(0, 54, 1f).apply { setMargins(3, 0, 3, 8) }) }
        root.addView(controls)
        prev.setOnClickListener { playAt((currentIndex - 1).coerceAtLeast(0)) }
        next.setOnClickListener { if (songs.isNotEmpty()) playAt((currentIndex + 1) % songs.size) }
        play.setOnClickListener {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
            else if (mediaPlayer != null) mediaPlayer?.start()
            else if (songs.isNotEmpty()) playAt(0)
        }
        val list = ListView(this).apply { divider = null; setBackgroundColor(bg) }
        root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 42)
        } else loadSongs(list)
    }

    private fun loadSongs(list: ListView) {
        val found = mutableListOf<Song>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        var cursor: Cursor? = null
        try {
            cursor = contentResolver.query(collection, projection, selection, null, sort)
            cursor?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    found.add(Song(id, c.getString(titleCol) ?: "Unknown", c.getString(artistCol) ?: "Unknown artist",
                        Uri.withAppendedPath(collection, id.toString())))
                }
            }
        } catch (_: Exception) { }
        songs = found
        list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_2, android.R.id.text1,
            songs.map { "${it.title}\n${it.artist}" })
        list.setOnItemClickListener { _, _, position, _ -> playAt(position) }
        status.text = if (songs.isEmpty()) "No music found — add audio files to the device" else "${songs.size} songs"
    }

    private fun playAt(index: Int) {
        if (index !in songs.indices) return
        try {
            mediaPlayer?.release()
            currentIndex = index
            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@MainActivity, songs[index].uri)
                setOnCompletionListener { if (songs.isNotEmpty()) playAt((currentIndex + 1) % songs.size) }
                prepare()
                start()
            }
            status.text = "Now playing: ${songs[index].title}"
        } catch (_: Exception) { status.text = "Couldn't play this track" }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 42 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            val list = root.getChildAt(root.childCount - 1) as? ListView
            if (list != null) loadSongs(list) else showMusic()
        } else if (requestCode == 42) {
            Toast.makeText(this, "Music permission is needed to list songs", Toast.LENGTH_LONG).show()
        }
    }

    override fun onBackPressed() {
        // Keep the user in the selected music-only screen. The hidden access gesture remains available.
    }

    override fun onDestroy() {
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }
}
