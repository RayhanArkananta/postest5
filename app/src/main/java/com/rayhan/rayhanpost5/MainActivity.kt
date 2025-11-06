package com.rayhan.rayhanpost5

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.rayhan.rayhanpost5.databinding.ActivityMainBinding
import com.rayhan.rayhanpost5.databinding.PostAddBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbPost: AppDatabase
    private lateinit var postAdapter: PostAdapter
    private val postList = mutableListOf<Post>()
    private lateinit var dialogLayout: PostAddBinding
    private var imageChosen: Uri? = null

    // Launcher pilih gambar
    private val selectImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { original ->
            try {
                val fileTemp = File(filesDir, "photo_${System.currentTimeMillis()}.jpg")
                contentResolver.openInputStream(original)?.use { input ->
                    fileTemp.outputStream().use { output -> input.copyTo(output) }
                }

                if (fileTemp.exists()) {
                    imageChosen = Uri.fromFile(fileTemp)
                    dialogLayout.imgPreview.apply {
                        setImageURI(imageChosen)
                        visibility = View.VISIBLE
                    }
                } else {
                    Toast.makeText(this, "Gagal menampilkan gambar", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Terjadi kesalahan saat memuat gambar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbPost = AppDatabase.getDatabase(this)

        setupProfileRecycler()
        setupPostRecycler()
        loadPosts()

        binding.btnAddPost.setOnClickListener { openDialogTambah() }

    }

    private fun setupProfileRecycler() {
        val dummyProfiles = listOf(
            Profile("Rayhan", R.drawable.gambar2),
            Profile("Arkananta", R.drawable.gambar5),
            Profile("Adrian", R.drawable.gambar1),
            Profile("Denis", R.drawable.gambar3),
            Profile("Tasya", R.drawable.gambar4),
            Profile("Marsha", R.drawable.gambar6),
            Profile("Maura", R.drawable.gambar7)
        )

        binding.rvProfile.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = ProfileAdapter(dummyProfiles)
        }
    }

    private fun setupPostRecycler() {
        postAdapter = PostAdapter(
            dataList = postList,
            onEditClick = { post -> tampilDialogEdit(post) },
            onRemoveClick = { post -> hapusPost(post) }
        )
        binding.rvPost.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }
    }

    private fun loadPosts() {
        lifecycleScope.launch(Dispatchers.IO) {
            val data = dbPost.postDao().fetchAllPosts()
            withContext(Dispatchers.Main) {
                postList.clear()
                postList.addAll(
                    data.map {
                        Post(
                            username = it.username,
                            caption = it.caption,
                            imageUri = it.imageUri?.let { uri -> Uri.parse(uri) },
                            imageRes = it.imageRes
                        )
                    }
                )
                postAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun openDialogTambah() {
        dialogLayout = PostAddBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout.root)
            .create()

        dialogLayout.btnChooseImage.setOnClickListener { selectImage.launch("image/*") }

        dialogLayout.btnSimpan.setOnClickListener {
            val nama = dialogLayout.etUsername.text.toString()
            val deskripsi = dialogLayout.etCaption.text.toString()

            if (nama.isNotEmpty() && deskripsi.isNotEmpty() && imageChosen != null) {
                val newEntity = PostEntity(username = nama, caption = deskripsi, imageUri = imageChosen.toString())

                lifecycleScope.launch(Dispatchers.IO) {
                    dbPost.postDao().addPost(newEntity)
                    withContext(Dispatchers.Main) {
                        loadPosts()
                        Toast.makeText(this@MainActivity, "Postingan tersimpan", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        imageChosen = null
                        dialogLayout.imgPreview.visibility = View.GONE
                    }
                }
            } else {
                Toast.makeText(this, "Lengkapi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun tampilDialogEdit(post: Post) {
        dialogLayout = PostAddBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout.root)
            .create()

        dialogLayout.etUsername.setText(post.username)
        dialogLayout.etCaption.setText(post.caption)

        if (post.imageUri != null) {
            dialogLayout.imgPreview.setImageURI(post.imageUri)
            dialogLayout.imgPreview.visibility = View.VISIBLE
        } else if (post.imageRes != null) {
            dialogLayout.imgPreview.setImageResource(post.imageRes)
            dialogLayout.imgPreview.visibility = View.VISIBLE
        }

        dialogLayout.tvChooseImage.text = "Ubah Gambar"
        dialogLayout.tvChooseImage.setOnClickListener { selectImage.launch("image/*") }

        dialogLayout.btnSimpan.text = "Perbarui"
        dialogLayout.btnSimpan.setOnClickListener {
            val newUser = dialogLayout.etUsername.text.toString()
            val newCaption = dialogLayout.etCaption.text.toString()

            if (newUser.isNotEmpty() && newCaption.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    val allPosts = dbPost.postDao().fetchAllPosts()
                    val target = allPosts.find { it.username == post.username && it.caption == post.caption }
                    target?.apply {
                        username = newUser
                        caption = newCaption
                        imageUri = imageChosen?.toString() ?: imageUri
                        dbPost.postDao().modifyPost(this)
                    }
                    withContext(Dispatchers.Main) {
                        loadPosts()
                        Toast.makeText(this@MainActivity, "Post diperbarui!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                }
            } else {
                Toast.makeText(this, "Lengkapi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun hapusPost(post: Post) {
        lifecycleScope.launch(Dispatchers.IO) {
            val posts = dbPost.postDao().fetchAllPosts()
            val target = posts.find { it.username == post.username && it.caption == post.caption }
            target?.let { dbPost.postDao().removePost(it) }
            withContext(Dispatchers.Main) {
                loadPosts()
                Toast.makeText(this@MainActivity, "Dihapus: ${post.username}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
