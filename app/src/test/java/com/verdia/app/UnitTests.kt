package com.verdia.app

import com.verdia.app.domain.model.GardenPlant
import com.verdia.app.domain.model.LightNeed
import com.verdia.app.domain.model.Plant
import com.verdia.app.util.PasswordHasher
import com.verdia.app.util.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {
    @Test fun emailValido() = assertNull(Validators.email("ana@correo.es"))
    @Test fun emailSinArroba() = assertNotNull(Validators.email("anacorreo.es"))
    @Test fun emailVacio() = assertNotNull(Validators.email(""))
    @Test fun passwordSinNumero() = assertNotNull(Validators.password("abcdefg"))
    @Test fun passwordCorta() = assertNotNull(Validators.password("a1"))
    @Test fun passwordValida() = assertNull(Validators.password("planta1"))
    @Test fun confirmacionDistinta() = assertNotNull(Validators.confirm("abc123", "abc124"))
}

class PasswordHasherTest {
    private val hasher = PasswordHasher()

    @Test fun mismaContrasenaVerifica() {
        val salt = hasher.newSalt()
        val hash = hasher.hash("planta1", salt)
        assertTrue(hasher.verify("planta1", salt, hash))
        assertFalse(hasher.verify("planta2", salt, hash))
    }

    @Test fun salesDistintasDanHashesDistintos() {
        assertNotEquals(hasher.hash("planta1", hasher.newSalt()), hasher.hash("planta1", hasher.newSalt()))
    }
}

class DomainTest {
    @Test fun nivelDeLuzSegunLux() {
        assertEquals(LightNeed.LOW, LightNeed.fromLux(200f))
        assertEquals(LightNeed.MEDIUM, LightNeed.fromLux(3_000f))
        assertEquals(LightNeed.HIGH, LightNeed.fromLux(40_000f))
    }

    private val plant = Plant(1, "Pothos", "E. aureum", "Interior", "🍃", "", LightNeed.LOW, 7, 1, "", false)
    private val day = 24L * 60 * 60 * 1000

    @Test fun necesitaAguaSiNuncaSeRego() =
        assertTrue(GardenPlant(plant, null, 0, lastWatered = null).needsWater())

    @Test fun noNecesitaAguaSiSeRegoHace2Dias() {
        val now = 100 * day
        assertFalse(GardenPlant(plant, null, 0, lastWatered = now - 2 * day).needsWater(now))
    }

    @Test fun necesitaAguaPasadosLosDias() {
        val now = 100 * day
        assertTrue(GardenPlant(plant, null, 0, lastWatered = now - 8 * day).needsWater(now))
    }
}
