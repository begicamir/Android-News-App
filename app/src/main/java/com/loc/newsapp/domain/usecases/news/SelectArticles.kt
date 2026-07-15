import com.loc.newsapp.data.local.NewsDAO
import com.loc.newsapp.domain.model.Article
import kotlinx.coroutines.flow.Flow

class SelectArticle(
    private val newsDAO : NewsDAO
)
{
    operator fun invoke() : Flow<List<Article>>{
        return newsDAO.getArticles()
    }
}