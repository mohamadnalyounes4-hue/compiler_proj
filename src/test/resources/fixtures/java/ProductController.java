package demo.web;

@Controller
public class ProductController {
    private List<Product> products;
    private Product product;

    @GetMapping("/products")
    public String list(Model model) {
        model.addAttribute("products", products);
        return "products";
    }

    @GetMapping("/products/{id}")
    public String details(Model model) {
        model.addAttribute("product", product);
        return "product-details";
    }

    @GetMapping("/products/add")
    public String add(Model model) {
        model.addAttribute("product", product);
        return "add-product";
    }
}
