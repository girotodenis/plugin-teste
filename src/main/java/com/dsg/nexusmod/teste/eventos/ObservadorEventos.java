package com.dsg.nexusmod.teste.eventos;

import java.util.concurrent.atomic.AtomicInteger;

import org.pf4j.Extension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.events.CarteiraAlteradaEvent;
import com.dsg.nexusmod.events.LoadMenuRequested;
import com.dsg.nexusmod.events.Observer;
import com.dsg.nexusmod.events.ObserverExtension;
import com.dsg.nexusmod.events.OpenSettingsRequested;

/**
 * Exemplo de extensão observadora: os métodos {@link Observer} são assinados
 * no EventBus do host pelo {@code ObserverRegistrar}.
 */
@Extension
public class ObservadorEventos implements ObserverExtension {

	private static final Logger log = LoggerFactory.getLogger(ObservadorEventos.class);

	private final AtomicInteger loadMenuCount = new AtomicInteger();
	private final AtomicInteger openSettingsCount = new AtomicInteger();
	private final AtomicInteger carteiraAlteradaCount = new AtomicInteger();

	@Observer
	public void aoSolicitarRecargaDeMenu(LoadMenuRequested event) {
		loadMenuCount.incrementAndGet();
		log.info("Evento recebido: {}", event);
	}

	@Observer
	public void aoSolicitarConfiguracoes(OpenSettingsRequested event) {
		openSettingsCount.incrementAndGet();
		log.info("Evento recebido: {}", event);
	}

	@Observer
	public void aoAlterarCarteira(CarteiraAlteradaEvent event) {
		carteiraAlteradaCount.incrementAndGet();
		log.info("Evento recebido de outro plugin: {}", event);
	}

	public int loadMenuCount() {
		return loadMenuCount.get();
	}

	public int openSettingsCount() {
		return openSettingsCount.get();
	}

	public int carteiraAlteradaCount() {
		return carteiraAlteradaCount.get();
	}
}
