package ru.hogwarts.school.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.IntStream;
import java.util.stream.LongStream;


@RestController
@RequestMapping("info")
public class InfoController {

    @Value("${server.port}")
    private String serverPort;

    @GetMapping("port")
    public String getPort() {
        return serverPort;
    }

    @GetMapping("sum")
    public long getSum() {
        return LongStream.rangeClosed(1, 1_000_000)
                .parallel()
                .sum();
    }

    //@GetMapping("sum")
    //public long getSum() {
    //    int n = 1_000_000;
    //
    //    return (n / 2) * (n + 1);
    //}

}
