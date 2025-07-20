import * as API from '../../src/lib/types/api';

export const mockReport: API.Report = {
    id: 1,
    type: 'threads',
    body: 'Inappropriate content',
    user: '/api/users/1',
    resource: '/api/threads/1',
    created_at: '2024-02-04',
    status: 'open'
};

export const mockUser: API.User = {
    email: 'testuser@example.com',
    language: 'en',
    rank: 1,
    image: '/api/images/user-avatar-123'
};

export const threadMetadata: API.ThreadMetadata = {
  answers: 43,
  closed: false
};

export const mockThread: API.Thread = {
    id: 1,
    title: 'Test Thread',
    body: 'Thread content',
    user: '/api/users/1',
    community: '/api/communities/1',
    tags: ['test1'],
    images: [
        '/api/images/aritcle-1-img1',
        '/api/images/aritcle-1-img2'
    ],
    meta:'/api/threads/1/metadata',
    created_at: '2024-01-01'
};

export const mockArticle: API.Article = {
    id: 1,
    title: "test article",
    body: "test body for article",
    created_at: "2024-04-02",
    user: '/api/users/user-123',
    community: '/api/communities/com-123',
    images: [
        '/api/images/aritcle-1-img1',
        '/api/images/aritcle-1-img2'
    ],
    tags: ['test1', 'test2']
};

export const mockCommunity: API.Community = {
    name: "test community",
    description: "testers Haven",
    tags: ['testing', 'vibetesting'],
    meta: '/api/communities/1/metadata',
    image: '/api/images/community-1-img1',
    admin: '/api/users/user-123',
}

export const communityMetadata: API.CommunityMetadata = {
    followers: 420,
    threads: 1,
    articles: 1
}

export const mockAnswer: API.Answer = {
    id: 1,
    body: 'Test answer body',
    created_at: '2023-01-01T00:00:00Z',
    meta: '/api/answers/1/metadata',
    user: '/api/users/user-123',
    parent: '/api/threads/456',
    images: [
        '/api/images/answer-1-img1',
        '/api/images/answer-1-img2'
    ]
};

export const mockAnswerMetadata: API.AnswerMetadata = {
    upvotes: 42,
    answers: 3
};

