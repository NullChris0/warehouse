package com.chris.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "出库模块")
@RestController
@RequestMapping("outstore")
public class OutstoreController {
}
