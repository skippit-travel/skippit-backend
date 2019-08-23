package com.tnt.skipper.rest.admin;

import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.service.area.AreaGroupService;
import com.tnt.skipper.transform.TransformAreaGroup;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/admin/area-groups")
public class AreaGroupRest {

	private AreaGroupService areaGroupService;

	/**
	 * Constructor
	 *
	 * @param areaGroupService
	 */
	public AreaGroupRest(AreaGroupService areaGroupService) {
		this.areaGroupService = areaGroupService;
	}

	/**
	 *
	 * @return
	 */
	@GetMapping
	public ResponseEntity get() {

		List<AreaGroup> areaGroups = areaGroupService.findAll();
		List<AreaGroupDto> dtos = areaGroups
				.stream()
				.map(TransformAreaGroup::toDtoAdmin)
				.collect(Collectors.toList());

		return ResponseEntity.ok(dtos);
	}

	/**
	 *
	 * @return
	 */
	@PutMapping
	public ResponseEntity put(@RequestBody List<AreaGroupDto> dtos) {

		List<Long> areasOld = areaGroupService.findAll()
				.stream()
				.map(BaseModel::getId)
				.collect(Collectors.toList());

		List<AreaGroup> areasToBeSaved = dtos
				.stream()
				.filter(dto -> dto.getId() == null || areasOld.contains(dto.getId()))
				.map(TransformAreaGroup::fromDtoAdmin)
				.collect(Collectors.toList());

		List<Long> areasToBeDeleted = areasOld
				.stream()
				.filter(areaOld -> dtos.stream().noneMatch(dto -> areaOld.equals(dto.getId())))
				.collect(Collectors.toList());

		if ( !ListUtils.isEmpty(areasToBeSaved) ) {
			areaGroupService.save(areasToBeSaved);
		}
		if ( !ListUtils.isEmpty(areasToBeDeleted) ) {
			areaGroupService.delete(areasToBeDeleted);
		}

		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity delete(@PathVariable Long id) {
		areaGroupService.delete(id);
		return ResponseEntity.ok(HttpStatus.OK);
	}
}
