package se.yrgo.theater.domain

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
class Seat(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var seatRow: Char,
    var num: Int,
    var price: BigDecimal,
    var description: String
)