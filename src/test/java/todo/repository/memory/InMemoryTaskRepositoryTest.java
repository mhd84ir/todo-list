package todo.repository.memory;

import todo.repository.TaskRepository;
import todo.repository.TaskRepositoryContract;

class InMemoryTaskRepositoryTest extends TaskRepositoryContract {
    @Override
    protected TaskRepository createEmpty() {
        return new InMemoryTaskRepository();
    }
}
