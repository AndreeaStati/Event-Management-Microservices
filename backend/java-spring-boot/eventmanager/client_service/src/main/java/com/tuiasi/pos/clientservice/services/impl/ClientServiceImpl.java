package com.tuiasi.pos.clientservice.services.impl;

import com.tuiasi.pos.clientservice.domain.dtos.ClientDto;
import com.tuiasi.pos.clientservice.domain.entities.ClientEntity;
import com.tuiasi.pos.clientservice.mappers.impl.ClientMapper;
import com.tuiasi.pos.clientservice.repositories.ClientRepository;
import com.tuiasi.pos.clientservice.services.ClientService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    @Override
    public ClientDto createClient(ClientDto clientDto) {
        ClientEntity entity = clientMapper.mapFrom(clientDto);
        ClientEntity saved = clientRepository.save(entity);
        return applyPrivacyRules(saved);
    }

    @Override
    public Optional<ClientDto> findClientById(String clientId) {
        return clientRepository.findById(clientId)
                .map(this::applyPrivacyRules);
    }

    @Override
    public List<ClientDto> findAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(this::applyPrivacyRules)
                .collect(Collectors.toList());
    }

    @Override
    public ClientDto updateClient(String clientId, ClientDto clientDto) {
        return clientRepository.findById(clientId)
                .map(existing -> {
                    if (clientDto.getEmail() != null) {
                        existing.setEmail(clientDto.getEmail());
                    }
                    if (clientDto.getFirstName() != null) {
                        existing.setFirstName(clientDto.getFirstName());
                    }
                    if (clientDto.getLastName() != null) {
                        existing.setLastName(clientDto.getLastName());
                    }
                    if (clientDto.getSocialLinks() != null) {
                        existing.setSocialLinks(clientDto.getSocialLinks());
                    }

                    ClientEntity saved = clientRepository.save(existing);
                    return applyPrivacyRules(saved);
                })
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + clientId));
    }

    @Override
    public void deleteByClientId(String clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new RuntimeException("Client not found with id: " + clientId);
        }
        clientRepository.deleteById(clientId);
    }


    private ClientDto applyPrivacyRules(ClientEntity entity) {
        ClientDto dto = clientMapper.mapTo(entity);

        if (!entity.isLastNamePublic()) {
            dto.setLastName(null);
        }
        if (!entity.isFirstNamePublic()) {
            dto.setFirstName(null);
        }

        if (entity.getSocialLinks() != null && entity.getSocialLinksPublic() != null) {
            Map<String, String> filteredLinks = entity.getSocialLinks().entrySet().stream()
                    .filter(e -> Boolean.TRUE.equals(entity.getSocialLinksPublic().get(e.getKey())))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            dto.setSocialLinks(filteredLinks);
        }

        return dto;
    }
}