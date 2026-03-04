package com.example.mobile_task_2

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobile_task_2.adapter.ProductAdapter
import com.example.mobile_task_2.data.ProductDatabase
import com.example.mobile_task_2.databinding.ActivityMainBinding
import com.example.mobile_task_2.model.Product
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: ProductDatabase
    private lateinit var adapter: ProductAdapter

    // We keep a local copy of the list so we know which item to delete when swiped
    private var productList = emptyList<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = ProductDatabase.getDatabase(this)

        // 1. Setup Adapter (Click to Edit)
        adapter = ProductAdapter(emptyList()) { clickedProduct ->
            val intent = Intent(this, AddEditActivity::class.java)
            intent.putExtra("PRODUCT_ID", clickedProduct.id)
            startActivity(intent)
        }
        binding.rvProducts.adapter = adapter
        binding.rvProducts.layoutManager = LinearLayoutManager(this)

        // 2. Setup Swipe to Delete
        setupSwipeToDelete()

        // 3. Observe Database Changes
        lifecycleScope.launch {
            database.productDao().getAllProducts().collect { products ->
                productList = products // Update our local copy
                adapter.updateList(products)
                updateTotalInvoice(products)
            }
        }

        // 4. Setup the new Floating Action Button to Add
        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                return false // We are not moving items up and down
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // Find out which item was swiped
                val position = viewHolder.adapterPosition
                val productToDelete = productList[position]

                // Delete it from the database
                lifecycleScope.launch {
                    database.productDao().deleteProduct(productToDelete)
                }
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.rvProducts)
    }

    private fun updateTotalInvoice(products: List<Product>) {
        val total = products.sumOf { it.finalPrice }
        binding.tvTotalInvoice.text = String.format("Total Invoice: $%.2f", total)
    }
}