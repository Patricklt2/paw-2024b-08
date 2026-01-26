export type Resources =
	| 'users'
	| 'sessions'
	| 'threads'
	| 'answers'
	| 'articles'
	| 'communities'
	| 'reports'
	| 'images';

export type Roles = 'USER' | 'ADMIN' | 'ROOT-ADMIN' | 'BLOCKED';
export type Languages = 'es' | 'en';

export type ResourceLink<
	Type extends Resources = Resources,
	ID extends string = string
> = `${`/${string}` | ''}/api/${Type}/${ID}`;

export type Paginated<T> = {
	_links?: {
		prev?: string;
		next?: string;
	};
	results: T[];
};

export type Session = {
	session: string;
	refresh: string;
};

export type User = {
	email: string;
	language: Languages;
	rank: number;
	image: ResourceLink<'images'>;
};

export type FullUser = User & {
	roles: Roles[];
};

export type Thread = {
	id: number;
	title: string;
	body: string;
	created_at: string;
	meta: ResourceLink<'threads', `${Thread['id']}/metadata`>;
	user: ResourceLink<'users'>;
	community?: ResourceLink<'communities'>;
	correct?: ResourceLink<'answers'>;
	images: ResourceLink<'images'>[];
	tags: string[];
};

export type ThreadMetadata = {
	answers: number;
	closed: boolean;
};

export type Answer = {
	id: number;
	body: string;
	created_at: string;
	meta: ResourceLink<'answers', `${Answer['id']}/metadata`>;
	user: ResourceLink<'users'>;
	parent: ResourceLink<'threads'>;
	images: ResourceLink<'images'>[];
};

export type AnswerMetadata = {
	upvotes: number;
	answers: number;
};

export type Article = {
	id: number;
	title: string;
	body: string;
	created_at: string;
	user: ResourceLink<'users'>;
	community: ResourceLink<'communities'>;
	images: ResourceLink<'images'>[];
	tags: string[];
};

export type Community = {
	name: string;
	description: string;
	tags: string[];
	meta: ResourceLink<'communities', `${Community['name']}/metadata`>;
	image: ResourceLink<'images'>;
	admin: ResourceLink<'users'>;
};

export type CommunityMetadata = {
	followers: number;
	threads: number;
	articles: number;
};

export type Report = {
	id: number;
	type: 'threads' | 'answers' | 'articles';
	status: 'open' | 'approved' | 'rejected';
	body: string;
	created_at: string;
	resource: ResourceLink<Report['type']>;
	user: ResourceLink<'users'>;
};
