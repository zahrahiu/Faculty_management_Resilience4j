package dcc.etudiant_service.FeignClient;


import dcc.etudiant_service.DTO.Filiere;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;

@FeignClient(
        name = "Filiere-Service",
        url = "http://localhost:8081/v1/filieres" // URL de  microservice filiere
)
public interface FiliereClient {


    @GetMapping("/{id}")

    //@TimeLimiter (name = "filiereTime",fallbackMethod = "fallbackGetFiliere")
    @Cacheable(value = "filiere-cache", key = "#id" )
    public Filiere getFiliereById(@PathVariable("id") Integer id);


    @GetMapping()
    @Retry(name = "filiereRetry",fallbackMethod = "fallbackGetALLFiliere")
    @RateLimiter(name = "filiereRate",fallbackMethod = "fallbackGetFiliere")
    @Bulkhead(name = "filiereBull",fallbackMethod = "fallbackGetFiliere")
    public List<Filiere> getFiliere();

    private Filiere fallbackGetFiliere(Integer idFiliere, Exception e) {
        return new Filiere(idFiliere, "not_exist", "not_exist");
    }

    default List<Filiere> fallbackGetALLFiliere(Exception e) {
        return new ArrayList<>();
    }

}