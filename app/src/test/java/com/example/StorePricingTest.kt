package com.example

import com.example.data.model.CatalogSeed
import com.example.data.model.OrderEntity
import com.example.data.model.formatCents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StorePricingTest {

    @Test
    fun `catalog seed products parse valid color swatches`() {
        assertTrue(CatalogSeed.initialProducts.size >= 10)
        CatalogSeed.initialProducts.forEach { product ->
            val colors = product.parsedColors()
            assertTrue("Expected color swatches for ${product.id}", colors.isNotEmpty())
        }
    }

    @Test
    fun `formatCents formats whole and fractional prices cleanly`() {
        assertEquals("$289", formatCents(28900))
        assertEquals("$74.50", formatCents(7450))
    }

    @Test
    fun `order entity parses encoded line items`() {
        val order = OrderEntity(
            orderNumber = "ATL-2048",
            itemsEncoded = "aether_headphones|Aether Studio Headphones|Warm Sand|2|28900;;kuro_pourover|Kuro Speckled Pour-Over Set|Oat Speckle|1|7400",
            itemCount = 3,
            subtotalCents = 65200,
            shippingCents = 0,
            discountCents = 6520,
            totalCents = 58680,
            promoCode = "ATELIER10",
            recipientName = "Elena Vance",
            shippingAddress = "418 Mercer Street, Portland, OR 97209",
            deliveryMethod = "Standard Courier",
            paymentLabel = "Saved Card",
            status = "Confirmed",
        )
        val parsed = order.parsedLineItems()
        assertEquals(2, parsed.size)
        assertEquals("Aether Studio Headphones", parsed[0].productName)
        assertEquals(2, parsed[0].quantity)
        assertEquals(7400, parsed[1].unitPriceCents)
    }
}
