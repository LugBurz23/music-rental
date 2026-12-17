package com.example

import java.util.concurrent.atomic.AtomicInteger

object RentalStorage {
    private val instrumentIdGen = AtomicInteger(4)
    private val rentalIdGen = AtomicInteger(1)

    private val instruments = mutableListOf(
        Instrument(1, "Fender Stratocaster", "guitar", 1200.0, true),
        Instrument(2, "Yamaha P-125", "keyboard", 800.0, true),
        Instrument(3, "Pearl Export", "drums", 1500.0, true)
    )
    private val rentals = mutableListOf<Rental>()

    @Synchronized
    fun reset() {
        instruments.clear()
        rentals.clear()
        instruments.addAll(
            listOf(
                Instrument(1, "Fender Stratocaster", "guitar", 1200.0, true),
                Instrument(2, "Yamaha P-125", "keyboard", 800.0, true),
                Instrument(3, "Pearl Export", "drums", 1500.0, true)
            )
        )
        instrumentIdGen.set(4)
        rentalIdGen.set(1)
    }

    @Synchronized
    fun getInstruments(category: String? = null, available: Boolean? = null): List<Instrument> {
        return instruments.filter { inst ->
            (category == null || inst.category.equals(category, ignoreCase = true)) &&
            (available == null || inst.available == available)
        }
    }

    @Synchronized
    fun getInstrument(id: Int): Instrument? = instruments.find { it.id == id }

    @Synchronized
    fun addInstrument(request: CreateInstrumentRequest): Instrument {
        val instrument = Instrument(
            id = instrumentIdGen.getAndIncrement(),
            name = request.name,
            category = request.category,
            pricePerDay = request.pricePerDay,
            available = true
        )
        instruments.add(instrument)
        return instrument
    }

    @Synchronized
    fun deleteInstrument(id: Int): Boolean {
        return instruments.removeIf { it.id == id }
    }

    @Synchronized
    fun getRentals(): List<Rental> = rentals.toList()

    @Synchronized
    fun createRental(request: CreateRentalRequest): Pair<Rental?, String?> {
        val instrument = instruments.find { it.id == request.instrumentId }
            ?: return null to "Instrument not found"
        if (!instrument.available) {
            return null to "Instrument is already rented"
        }
        if (request.days <= 0) {
            return null to "Days must be greater than 0"
        }
        val index = instruments.indexOfFirst { it.id == instrument.id }
        if (index != -1) {
            instruments[index] = instrument.copy(available = false)
        }
        val rental = Rental(
            id = rentalIdGen.getAndIncrement(),
            instrumentId = instrument.id,
            customerName = request.customerName,
            days = request.days,
            totalPrice = instrument.pricePerDay * request.days,
            active = true
        )
        rentals.add(rental)
        return rental to null
    }

    @Synchronized
    fun returnRental(rentalId: Int): Pair<Rental?, String?> {
        val index = rentals.indexOfFirst { it.id == rentalId }
        if (index == -1) return null to "Rental not found"
        val rental = rentals[index]
        if (!rental.active) return null to "Rental is already closed"
        val updatedRental = rental.copy(active = false)
        rentals[index] = updatedRental

        val instIndex = instruments.indexOfFirst { it.id == rental.instrumentId }
        if (instIndex != -1) {
            instruments[instIndex] = instruments[instIndex].copy(available = true)
        }
        return updatedRental to null
    }
}