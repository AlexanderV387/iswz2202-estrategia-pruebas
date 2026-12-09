package com.udla.pruebas.commission;

import java.util.List;

/** Origen de los tramos (configuracion, base de datos, etc.). Se mockea en las pruebas. */
public interface TierProvider {

    List<Tier> tiers();
}
