package com.smartassurance.service;

import com.smartassurance.dto.ClientDto;
import com.smartassurance.entity.Client;
import com.smartassurance.repository.ClientRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public void save(ClientDto dto) {
        Client client = new Client();
        client.setNom(dto.getNom());
        client.setType(dto.getType());
        client.setEmail(dto.getEmail());
        client.setTelephone(dto.getTelephone());
        client.setDateCreation(LocalDate.now());
        clientRepository.save(client);
    }
}