/**
 * Copyright 2024 Sebastian Proksch
 * 
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 * 
 * http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package server.api;

import java.util.LinkedList;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import commons.Person;
import server.database.PersonRepository;

@RestController
@RequestMapping("/api/people")
public class PersonListingController {
    private final PersonRepository personRepo;


	public PersonListingController(PersonRepository personRepo) {
		this.personRepo = personRepo;
	}

	@GetMapping("/")
	public List<Person> list()
    {
		return personRepo.findAll();
	}

	@PostMapping("/")
	public List<Person> add(@RequestBody Person p)
    {
		if (!personRepo.findAll().contains(p)) {
			personRepo.save(p);
        }
		return personRepo.findAll();
	}
}