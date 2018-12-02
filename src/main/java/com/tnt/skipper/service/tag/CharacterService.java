package com.tnt.skipper.service.tag;

import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.repository.licence.LicenceRepository;
import com.tnt.skipper.repository.tag.CharacterRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(CharacterService.SPRING_KEY)
public class CharacterService extends AbstractService<Character, CharacterRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.tag.CharacterService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public CharacterService(CharacterRepository repo) {
        super(repo);
    }
}
