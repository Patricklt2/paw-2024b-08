package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.persistence.TagDao;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TagServiceImpl implements TagService {
    private final TagDao tagDao;

    public TagServiceImpl(final TagDao tagDao) {this.tagDao = tagDao;}

    @Override
    public Optional<Tag> findById(long id){return tagDao.findById(id);}

    @Override
    public Optional<Tag> findByName(String name){return tagDao.findByName(name);}

    @Override
    @Deprecated
    public List<Tag> getAll(){return tagDao.getAll();}

    @Override
    public Pagination<Tag> getAllPaginated(final int pageNum, final int pageSize){
        if(pageNum < 1 || pageSize < 1){
            throw new IllegalArgumentException("Page Size and Page Number must be greater than 0.");
        }

        return tagDao.getAllPaginated(pageNum, pageSize);
    }
}
