package todo.repository.memory;

import todo.repository.UserRepository;
import todo.repository.UserRepositoryContract;

class InMemoryUserRepositoryTest extends UserRepositoryContract {
    @Override
    protected UserRepository createEmpty() {
        return new InMemoryUserRepository();
    }
}
