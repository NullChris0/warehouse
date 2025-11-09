package com.chris.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "调货模块")
@RestController
@RequestMapping("transshipment")
public class TransshipmentController {
}
