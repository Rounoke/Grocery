package com.example.grocery

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.grocery.ui.theme.GroceryTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeActivity : ComponentActivity(), OnCartChangedListener {

    private var cartCount = 0
    private lateinit var tvCartCount: TextView

    private lateinit var db: AppDatabase
    private var totalItemsInCart = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        db = AppDatabase.getDatabase(this)     //Room DataBase
        tvCartCount = findViewById(R.id.tvCartCount)          //initializing the Cart items counting
        val btnCartIcon = findViewById<ImageButton>(R.id.btnCartIcon)

        //OPEN CART SCREEN LOGIC
        btnCartIcon.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
        }

        // 1. SETUP CATEGORY GRID
        setupCategoryGrid()

        // 2. SETUP FRUITS & VEGETABLES (Horizontal)
        setupFruitsSection()

        // 3. SETUP STAPLES & PANTRY (Horizontal)
        setupStaplesSection()

        // 4. SETUP DAIRY & EGGS (Horizontal)
        setupDairySection()

        //5. SETUP SNACKS & DRINKS
        setupSnacksSection()

        //6. SETUP HOUSEHOLD
        setupHouseholdSection()

        //7. SETUP PERSONAL CARE
        setupPersonalSection()


        observeCartCount() // Keep the badge updated


    }


    // This is the implementation of the "CALL"
    override fun onProductAdded(product: Product) {
        lifecycleScope.launch(Dispatchers.IO) {
            val item = CartItem(
                name = product.name,
                price = product.price,
                quantity = product.quantity,
                image = product.image,
                count = 1
            )
            db.cartDao().insertOrUpdate(item)
        }
    }


    private fun observeCartCount() {
        lifecycleScope.launch {
            db.cartDao().getAllCartItems().collect { items ->
                val count = items.sumOf { it.count }
                tvCartCount.text = count.toString()
            }
        }
    }



    private fun setupCategoryGrid() {
        val rvCategories = findViewById<RecyclerView>(R.id.rvCategories)

        val categories = listOf(
            Category("Fruits & Vegetables", R.drawable.ic_fruits),
            Category("Dairy & Eggs", R.drawable.ic_dairy),
            Category("Staples & Pantry", R.drawable.ic_staples),
            Category("Snacks & Drinks", R.drawable.ic_snacks),
            Category("Household", R.drawable.ic_household),
            Category("Personal Care", R.drawable.ic_personal)
        )

        rvCategories.layoutManager = GridLayoutManager(this, 3)
        rvCategories.adapter = CategoryAdapter(categories)
        rvCategories.isNestedScrollingEnabled = false // Keeps scrolling smooth
    }



    private fun setupFruitsSection() {
        val rvFruits = findViewById<RecyclerView>(R.id.rvFruits)

        val fruits = listOf(
            Product("Apple", R.drawable.prod_apple, "₹170", "1 kg"),
            Product("Banana", R.drawable.prod_banana, "₹47", "1 dozen"),
            Product("Mango(Langra)", R.drawable.prod_mango, "₹69", "500 g"),
            Product("Onions", R.drawable.prod_onion, "₹35", "1 kg"),
            Product("Potatoes", R.drawable.prod_potato, "₹19", "1 kg"),
            Product("Cauliflower", R.drawable.prod_cauliflower, "₹27", "1 pcs"),
            Product("Garlic", R.drawable.prod_garlic, "₹29", "200 g"),
            Product("Carrot", R.drawable.prod_carrot, "₹32", "500 g"),
            Product("Tomato", R.drawable.prod_tomato, "₹25", "500 g"),
            Product("Ginger", R.drawable.prod_ginger, "₹35", "200 g")

        )

        rvFruits.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvFruits.adapter = ProductAdapter(fruits, this)
    }

    private fun setupStaplesSection() {
        val rvStaples = findViewById<RecyclerView>(R.id.rvStaples)

        val staples = listOf(
            Product("Fortune Oil", R.drawable.prod_oil, "₹155", "1 litre"),
            Product("Basmati Rice", R.drawable.prod_rice, "₹93", "1 kg"),
            Product("Tata Salt", R.drawable.prod_salt, "₹25", "1 kg"),
            Product("Aashirvaad Atta", R.drawable.prod_atta, "₹230", "5 kg"),
            Product("Ganesh Maida", R.drawable.prod_maida, "₹25", "1 kg"),
            Product("Emami Refined Soyabean Oil ", R.drawable.prod_soyabean, "₹131", "730 litre"),
            Product("Everest Chilli Powder", R.drawable.prod_chilli, "₹85", "100 g"),
            Product("Catch Jeera Powder", R.drawable.prod_jeera, "₹56", "100 g"),
            Product("Sunrise Haldi Powder", R.drawable.prod_haldi, "₹61", "200 g"),
            Product("Sugar Free Natura", R.drawable.prod_sugar, "₹140", "100 g")
        )

        rvStaples.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvStaples.adapter = ProductAdapter(staples, this)
    }

    private fun setupDairySection() {
        val rvDairy = findViewById<RecyclerView>(R.id.rvDairy)

        val dairy = listOf(
            Product("Amul Gold Milk", R.drawable.prod_milk, "₹32", "500 ml"),
            Product("Brown Bread", R.drawable.prod_bread, "₹40", "1 packet"),
            Product("Mother India Paneer", R.drawable.prod_paneer, "₹89", "200 g"),
            Product("Eggs", R.drawable.prod_egg, "₹77", "1 dozen"),
            Product("Amul Masti Dahi", R.drawable.prod_dahi, "₹35", "390 ml"),
            Product("Britannia Cheese", R.drawable.prod_cheese, "₹111", "200 g"),
            Product("Amul Butter", R.drawable.prod_butter, "₹35", "50 g"),
            Product("Britannia Marie Gold", R.drawable.prod_biscuit, "₹37", "250 g"),
            Product("Parle Hide&Seek Cookies", R.drawable.prod_cookie, "₹46", "100 g"),
            Product("Red Cow Ghee", R.drawable.prod_ghee, "₹75", "100 ml")
        )

        rvDairy.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvDairy.adapter = ProductAdapter(dairy, this)

    }

    private fun setupSnacksSection() {
        val rvSnacks = findViewById<RecyclerView>(R.id.rvSnacks)

        val snacks = listOf(
            Product("Lay's Magic Masala Chips", R.drawable.prod_lays, "₹25", "58 g"),
            Product("Uncle Chipps Plain Salted", R.drawable.prod_uncle, "₹20", "53 g"),
            Product("Bingo Mad Angles Crips", R.drawable.prod_bingo, "₹19", "60 g"),
            Product("Sprite Lime Flavored Soft Drink", R.drawable.prod_sprite, "₹40", "750 ml"),
            Product("Coca-Cola Soft Drink", R.drawable.prod_coke, "₹40", "750 ml"),
            Product("Thums Up Cola Soft Drink", R.drawable.prod_thums, "₹85", "2 l"),
            Product("Maggi Masala 2 Minutes Noodles", R.drawable.prod_maggi, "₹58", "300 g"),
            Product("Knorr Classic Chicken Soup", R.drawable.prod_knorr, "₹65", "42 g"),
            Product("Tata Tea Gold", R.drawable.prod_tea, "₹135", "250 g"),
            Product("Nescafe Classic 100% Pure Coffee", R.drawable.prod_coffee, "₹235", "45 g")
        )

        rvSnacks.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvSnacks.adapter = ProductAdapter(snacks, this)

    }

    private fun setupHouseholdSection() {
        val rvHouse = findViewById<RecyclerView>(R.id.rvHousehold)

        val house = listOf(
            Product("Odonil Lavender Mist Room Freshener", R.drawable.prod_odonil, "₹99", "220 ml"),
            Product("Vim Lemon Dishwash Liquid Gel", R.drawable.prod_vim, "₹20", "130 ml"),
            Product("Scotch Brite Scrub Pad", R.drawable.prod_scotch, "₹20", "1 pc"),
            Product("Surf Excel Wash Detergent Powder", R.drawable.prod_surf, "₹65", "500 g"),
            Product("Lizol Disinfectant Floor Cleaner", R.drawable.prod_lizol, "₹225", "1 l"),
            Product("All Out Mosquito Vapouriser", R.drawable.prod_allout, "₹105", "1 Unit 1 Refill"),
            Product("HIT Crawling Insect Killer", R.drawable.prod_hit, "₹166", "400 ml"),
            Product("Cello Frosty Bucket(Blue)", R.drawable.prod_bucket, "₹280", "1 pc"),
            Product("Nayasa Frosty Bathroom Mug", R.drawable.prod_mug, "₹50", "1 pc"),
            Product("Harpic Power Plus", R.drawable.prod_harpic, "₹46", "200 ml"),
        )

        rvHouse.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvHouse.adapter = ProductAdapter(house, this)

    }


    private fun setupPersonalSection() {
        val rvPersonal = findViewById<RecyclerView>(R.id.rvPersonal)

        val personal = listOf(
            Product("Garnier Men Face Wash", R.drawable.prod_face, "₹199", "150 g"),
            Product("Clinic Plus Shampoo", R.drawable.prod_shampoo, "₹150", "175 ml"),
            Product("Dove Conditioner", R.drawable.prod_dove, "₹194", "175 ml"),
            Product("Cinthol Lime Bath Soap", R.drawable.prod_soap, "₹155", "4 x 150g"),
            Product("Axe Body Deodorant", R.drawable.prod_axe, "₹130", "200 ml"),
            Product("Gillette Shaving Foam", R.drawable.prod_foam, "₹145", "250 g"),
            Product("Pond'S Sunscreen SPF 50 PA+++ ", R.drawable.prod_sunscreen, "₹270", "80 g"),
            Product("Nivea Soft Moisturizer Cream ", R.drawable.prod_nivea, "₹188", "100 ml"),
            Product("Dabur Red Paste", R.drawable.prod_paste, "₹135", "100 g"),
            Product("Set Wet Styling Hair Gel", R.drawable.prod_gel, "₹89", "100 g"),
        )

        rvPersonal.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvPersonal.adapter = ProductAdapter(personal, this)

    }

}