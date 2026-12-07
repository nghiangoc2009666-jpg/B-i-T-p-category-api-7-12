package vn.iotstar.controller.api;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.entity.Category;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/category")
public class CategoryAPIController {

	@Autowired
	private ICategoryService categoryService;

	@Autowired
	private IStorageService storageService;

	// GET /api/category
	@GetMapping
	public ResponseEntity<?> getAllCategory() {
		return new ResponseEntity<Response>(new Response(true, "Thành công", categoryService.findAll()),
				HttpStatus.OK);
	}

	// POST /api/category/getCategory  (form-data: id)
	@PostMapping(path = "/getCategory")
	public ResponseEntity<?> getCategory(@RequestParam("id") Long id) {
		Optional<Category> category = categoryService.findById(id);
		if (category.isPresent()) {
			return new ResponseEntity<Response>(new Response(true, "Thành công", category.get()), HttpStatus.OK);
		}
		return new ResponseEntity<Response>(new Response(false, "Thất bại", null), HttpStatus.NOT_FOUND);
	}

	// POST /api/category/addCategory  (form-data: categoryName, icon)
	@PostMapping(path = "/addCategory")
	public ResponseEntity<?> addCategory(@RequestParam("categoryName") String categoryName,
			@RequestParam(value = "icon", required = false) MultipartFile icon) {
		if (categoryService.findByCategoryName(categoryName).isPresent()) {
			return new ResponseEntity<Response>(new Response(false, "Category đã tồn tại trong hệ thống", null),
					HttpStatus.BAD_REQUEST);
		}
		Category category = new Category();
		if (icon != null && !icon.isEmpty()) {
			String fileName = storageService.getSorageFilename(icon, UUID.randomUUID().toString());
			storageService.store(icon, fileName);
			category.setIcon(fileName);
		}
		category.setCategoryName(categoryName);
		categoryService.save(category);
		return new ResponseEntity<Response>(new Response(true, "Thêm thành công", category), HttpStatus.OK);
	}

	// PUT /api/category/updateCategory  (form-data: categoryId, categoryName, icon [tùy chọn])
	@PutMapping(path = "/updateCategory")
	public ResponseEntity<?> updateCategory(@RequestParam("categoryId") Long categoryId,
			@RequestParam("categoryName") String categoryName,
			@RequestParam(value = "icon", required = false) MultipartFile icon) {
		Optional<Category> optCategory = categoryService.findById(categoryId);
		if (optCategory.isEmpty()) {
			return new ResponseEntity<Response>(new Response(false, "Không tìm thấy Category", null),
					HttpStatus.NOT_FOUND);
		}
		Category category = optCategory.get();
		if (icon != null && !icon.isEmpty()) {
			String fileName = storageService.getSorageFilename(icon, UUID.randomUUID().toString());
			storageService.store(icon, fileName);
			category.setIcon(fileName);
		}
		category.setCategoryName(categoryName);
		categoryService.save(category);
		return new ResponseEntity<Response>(new Response(true, "Cập nhật thành công", category), HttpStatus.OK);
	}

	// DELETE /api/category/deleteCategory  (form-data hoặc ?categoryId=)
	@DeleteMapping(path = "/deleteCategory")
	public ResponseEntity<?> deleteCategory(@RequestParam("categoryId") Long categoryId) {
		Optional<Category> optCategory = categoryService.findById(categoryId);
		if (optCategory.isEmpty()) {
			return new ResponseEntity<Response>(new Response(false, "Không tìm thấy Category", null),
					HttpStatus.NOT_FOUND);
		}
		categoryService.delete(optCategory.get());
		return new ResponseEntity<Response>(new Response(true, "Xóa thành công", optCategory.get()), HttpStatus.OK);
	}

	// GET /api/category/images/{filename}  -> xem icon đã upload
	@GetMapping("/images/{filename:.+}")
	public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
		Resource file = storageService.loadAsResource(filename);
		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
				.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
				.body(file);
	}
}
