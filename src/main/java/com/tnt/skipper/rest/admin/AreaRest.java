package com.tnt.skipper.rest.admin;

import com.tnt.skipper.dto.area.AreaDto;
import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.service.area.AreaService;
import com.tnt.skipper.transform.TransformArea;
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
@RequestMapping(value = "${skipper.rest.base-url}/admin/areas")
public class AreaRest {

	private AreaService areaService;

	/**
	 * Constructor
	 *
	 * @param areaService
	 */
	public AreaRest(AreaService areaService) {
		this.areaService = areaService;
	}

	/**
	 *
	 * @return
	 */
	@GetMapping
	public ResponseEntity get() {

		List<Area> areas = areaService.findAll();
		List<AreaDto> dtos = areas
				.stream()
				.map(TransformArea::toDtoAdmin)
				.collect(Collectors.toList());

		return ResponseEntity.ok(dtos);
	}

	/**
	 *
	 * @return
	 */
	@PutMapping
	public ResponseEntity put(@RequestBody List<AreaDto> dtos) {

		List<Long> areasOld = areaService.findAll()
				.stream()
				.map(BaseModel::getId)
				.collect(Collectors.toList());

		List<Area> areasToBeSaved = dtos
				.stream()
				.filter(dto -> dto.getId() == null || areasOld.contains(dto.getId()))
				.map(TransformArea::fromDtoAdmin)
				.collect(Collectors.toList());

		List<Long> areasToBeDeleted = areasOld
				.stream()
				.filter(areaOld -> dtos.stream().noneMatch(dto -> areaOld.equals(dto.getId())))
				.collect(Collectors.toList());

		if ( !ListUtils.isEmpty(areasToBeSaved) ) {
			areaService.save(areasToBeSaved);
		}
		if ( !ListUtils.isEmpty(areasToBeDeleted) ) {
			areaService.delete(areasToBeDeleted);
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
		areaService.delete(id);
		return ResponseEntity.ok(HttpStatus.OK);
	}
}
