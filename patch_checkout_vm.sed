/fun applyCoupon(code: String) {/,/}/c\
    fun setDiscount(discount: Double, code: String) {\
        _uiState.update { it.copy(discount = discount, couponCode = code, error = null) }\
    }
