package ie.atu.mystuff.data

// Result of the query that sums the value of the items in one category
data class CategoryTotal(
    val category: String,
    val total: Double
)
