package com.dsg.nexusmod.teste.eventos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
import com.dsg.nexusmod.events.LoadMenuRequested;
import com.dsg.nexusmod.events.OpenSettingsRequested;
import com.dsg.nexusmod.osgi.ObserverRegistrar;
import com.dsg.ui.HostEventBus;

class ObservadorEventosIntegrationTest {

	@Test
	void observadorDoPluginTesteRecebeEventosDoHostEDeOutroPlugin() {
		HostEventBus bus = new HostEventBus();
		ObserverRegistrar registrar = new ObserverRegistrar(bus);
		ObservadorEventos observer = new ObservadorEventos();
		registrar.register("teste-plugin", observer);

		bus.publish(new LoadMenuRequested());
		bus.publish(new OpenSettingsRequested());
		// Simula o plugin-renda publicando no mesmo EventBus do host.
		bus.publish(new CarteiraAlteradaEvent(42L, "Carteira Renda"));

		assertEquals(1, observer.loadMenuCount());
		assertEquals(1, observer.openSettingsCount());
		assertEquals(1, observer.carteiraAlteradaCount());

		registrar.unregister("teste-plugin");
		bus.publish(new LoadMenuRequested());
		assertEquals(1, observer.loadMenuCount());
	}
}
